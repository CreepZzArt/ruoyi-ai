package com.ruoyi.ai.manager;

import com.ruoyi.ai.domain.AiApiConfig;
import com.ruoyi.ai.mapper.AiApiConfigMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import jakarta.annotation.PostConstruct;
import org.jasypt.encryption.StringEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * API配置管理器（带解密缓存和轮询）
 */
@Component
public class ApiConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ApiConfigManager.class);

    @Autowired
    private AiApiConfigMapper apiConfigMapper;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;  // 改为 Object, Object

    @Autowired
    private StringEncryptor encryptor;

    // 本地解密缓存
    private final Map<Long, DecryptedKeyHolder> decryptedKeyCache = new ConcurrentHashMap<>();

    // 轮询计数器
    private final Map<Long, AtomicInteger> roundRobinCounters = new ConcurrentHashMap<>();

    // 定时任务，清理过期缓存
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @PostConstruct
    public void init() {
        // 每小时清理一次过期缓存
        scheduler.scheduleAtFixedRate(this::cleanExpiredKeys, 1, 1, TimeUnit.HOURS);
    }

    /**
     * 获取可用的API配置
     */
    public AiApiConfig getAvailableConfig(Long configId, Long factoryId) {
        // 如果指定了具体配置
        if (configId != null && configId > 0) {
            AiApiConfig config = getConfigById(configId);
            if (config == null) {
                throw new ServiceException("指定的API配置不存在");
            }
            if (!"0".equals(config.getStatus())) {
                throw new ServiceException("指定的API配置已禁用");
            }
            // 解密密钥
            config.setDecryptedKey(getDecryptedKey(config));
            return config;
        }

        // 获取该厂商下所有可用配置
        List<AiApiConfig> configs = getAvailableConfigsByFactory(factoryId);
        if (configs.isEmpty()) {
            throw new ServiceException("厂商[" + factoryId + "]无可用的API配置");
        }

        // 加权轮询
        AiApiConfig selected = weightedRoundRobin(configs, factoryId);
        // 解密密钥
        selected.setDecryptedKey(getDecryptedKey(selected));

        return selected;
    }

    /**
     * 根据ID获取配置（带Redis缓存）
     */
    private AiApiConfig getConfigById(Long id) {
        String cacheKey = "ai:apiconfig:id:" + id;
        log.info("从Redis获取API配置, key: {}, id: {}", cacheKey, id);

        // 从Redis获取
        AiApiConfig config = (AiApiConfig) redisTemplate.opsForValue().get(cacheKey);
        if (config != null) {
            log.info("从Redis缓存获取到API配置: {}", config.getConfigName());
            return config;
        }

        // 从数据库获取
        log.info("从数据库获取API配置, id: {}", id);
        config = apiConfigMapper.selectAiApiConfigById(id);
        if (config != null) {
            log.info("从数据库获取到API配置: {}, factoryId: {}", config.getConfigName(), config.getFactoryId());
            redisTemplate.opsForValue().set(cacheKey, config, 10, TimeUnit.MINUTES);
        } else {
            log.error("数据库中没有找到API配置, id: {}", id);
        }

        return config;
    }

    /**
     * 获取厂商下的可用配置（带Redis缓存）
     */
    private List<AiApiConfig> getAvailableConfigsByFactory(Long factoryId) {
        String cacheKey = "ai:apiconfigs:factory:" + factoryId;

        // 从Redis获取
        List<AiApiConfig> configs = (List<AiApiConfig>) redisTemplate.opsForValue().get(cacheKey);
        if (configs != null) {
            return configs;
        }

        // 从数据库获取
        configs = apiConfigMapper.selectAvailableByFactoryId(factoryId);
        if (!configs.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, configs, 1, TimeUnit.MINUTES);
        }

        return configs;
    }

    /**
     * 获取解密后的密钥（带本地缓存）
     */
    private String getDecryptedKey(AiApiConfig config) {
        Long configId = config.getId();

        // 从本地缓存获取
        DecryptedKeyHolder holder = decryptedKeyCache.get(configId);
        if (holder != null && !holder.isExpired()) {
            return holder.getDecryptedKey();
        }

        // 解密
        String decrypted = decrypt(config.getApiKey());

        // 存入本地缓存（1小时过期）
        decryptedKeyCache.put(configId, new DecryptedKeyHolder(decrypted,
                System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)));

        return decrypted;
    }

    /**
     * 加权轮询算法
     */
    private AiApiConfig weightedRoundRobin(List<AiApiConfig> configs, Long factoryId) {
        if (configs.size() == 1) {
            return configs.get(0);
        }

        // 计算总权重
        int totalWeight = configs.stream().mapToInt(AiApiConfig::getWeight).sum();

        // 获取或创建计数器
        AtomicInteger counter = roundRobinCounters.computeIfAbsent(factoryId,
                k -> new AtomicInteger(0));

        int current = counter.getAndIncrement();
        if (current > 10000) {  // 防止溢出
            counter.set(0);
            current = 0;
        }

        int mod = current % totalWeight;
        int temp = 0;

        for (AiApiConfig config : configs) {
            temp += config.getWeight();
            if (mod < temp) {
                return config;
            }
        }

        return configs.get(0);
    }

    /**
     * 解密
     */
    private String decrypt(String encrypted) {
        try {
            if (StringUtils.isEmpty(encrypted)) {
                return "";
            }

            String toDecrypt = encrypted;

            // 移除 ENC() 前缀
            if (encrypted.startsWith("ENC(") && encrypted.endsWith(")")) {
                toDecrypt = encrypted.substring(4, encrypted.length() - 1);
                log.debug("移除ENC前缀，待解密字符串长度: {}", toDecrypt.length());
            }

            // 解密
            String decrypted = encryptor.decrypt(toDecrypt);
            log.debug("解密成功，密钥前缀: {}", decrypted.substring(0, Math.min(10, decrypted.length())));
            return decrypted;

        } catch (Exception e) {
            log.error("解密失败: {}", e.getMessage());
            // 解密失败时返回原值
            return encrypted;
        }
    }

    /**
     * 清理过期的解密缓存
     */
    private void cleanExpiredKeys() {
        long now = System.currentTimeMillis();
        decryptedKeyCache.entrySet().removeIf(entry -> entry.getValue().isExpired(now));
        log.info("清理过期解密缓存，剩余: {}", decryptedKeyCache.size());
    }

    /**
     * 解密密钥持有者（带过期时间）
     */
    private static class DecryptedKeyHolder {
        private final String decryptedKey;
        private final long expireTime;

        public DecryptedKeyHolder(String decryptedKey, long expireTime) {
            this.decryptedKey = decryptedKey;
            this.expireTime = expireTime;
        }

        public String getDecryptedKey() {
            return decryptedKey;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }

        public boolean isExpired(long now) {
            return now > expireTime;
        }
    }
}