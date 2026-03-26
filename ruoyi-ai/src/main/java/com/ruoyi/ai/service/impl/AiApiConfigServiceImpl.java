package com.ruoyi.ai.service.impl;

import com.ruoyi.ai.domain.AiApiConfig;
import com.ruoyi.ai.manager.ApiConfigManager;
import com.ruoyi.ai.mapper.AiApiConfigMapper;
import com.ruoyi.ai.service.IAiApiConfigService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import org.jasypt.encryption.StringEncryptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * API配置Service业务层处理
 */
@Service
public class AiApiConfigServiceImpl implements IAiApiConfigService {


    private static final Logger log = LoggerFactory.getLogger(ApiConfigManager.class);

    @Autowired
    private AiApiConfigMapper aiApiConfigMapper;

    @Autowired
    private StringEncryptor encryptor;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    // 轮询计数器
    private final ConcurrentHashMap<Long, AtomicInteger> roundRobinCounters = new ConcurrentHashMap<>();

    @Override
    public AiApiConfig selectAiApiConfigById(Long id) {
        return aiApiConfigMapper.selectAiApiConfigById(id);
    }

    @Override
    public List<AiApiConfig> selectAiApiConfigList(AiApiConfig aiApiConfig) {
        return aiApiConfigMapper.selectAiApiConfigList(aiApiConfig);
    }

    @Override
    public List<AiApiConfig> selectAvailableByFactoryId(Long factoryId) {
        return aiApiConfigMapper.selectAvailableByFactoryId(factoryId);
    }

    @Override
    public AiApiConfig getAvailableConfig(Long factoryId) {
        List<AiApiConfig> configs = aiApiConfigMapper.selectAvailableByFactoryId(factoryId);
        if (configs == null || configs.isEmpty()) {
            return null;
        }

        // 如果只有一个配置，直接返回
        if (configs.size() == 1) {
            AiApiConfig config = configs.get(0);
            config.setDecryptedKey(decryptApiKey(config.getApiKey()));
            return config;
        }

        // 加权轮询
        AiApiConfig selected = weightedRoundRobin(configs, factoryId);
        selected.setDecryptedKey(decryptApiKey(selected.getApiKey()));
        return selected;
    }

    /**
     * 加权轮询算法
     */
    private AiApiConfig weightedRoundRobin(List<AiApiConfig> configs, Long factoryId) {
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

        return configs.get(0);  // 保底
    }

    @Override
    public int insertAiApiConfig(AiApiConfig aiApiConfig) {
        // 加密API密钥
        if (StringUtils.isNotEmpty(aiApiConfig.getApiKey())) {
            aiApiConfig.setApiKey(encryptApiKey(aiApiConfig.getApiKey()));
        }
        aiApiConfig.setCreateTime(DateUtils.getNowDate());
        return aiApiConfigMapper.insertAiApiConfig(aiApiConfig);
    }

    @Override
    public int updateAiApiConfig(AiApiConfig aiApiConfig) {
        // 如果API密钥有变化，需要重新加密
        if (StringUtils.isNotEmpty(aiApiConfig.getApiKey())) {
            // 检查是否是明文（简单判断：如果包含常见字符，认为是明文）
            if (!aiApiConfig.getApiKey().startsWith("ENC(")) {
                aiApiConfig.setApiKey(encryptApiKey(aiApiConfig.getApiKey()));
            }
        }
        aiApiConfig.setUpdateTime(DateUtils.getNowDate());
        int result = aiApiConfigMapper.updateAiApiConfig(aiApiConfig);

        // ========== 添加缓存清除逻辑 ==========
        if (result > 0 && aiApiConfig.getId() != null) {
            String cacheKey = "ai:apiconfig:id:" + aiApiConfig.getId();
            redisTemplate.delete(cacheKey);
        }
        // ====================================

        return result;
    }

    @Override
    public int deleteAiApiConfigByIds(Long[] ids) {
        String[] strIds = Arrays.stream(ids)
                .map(String::valueOf)
                .toArray(String[]::new);
        return aiApiConfigMapper.deleteAiApiConfigByIds(strIds);
    }

    @Override
    public int deleteAiApiConfigById(Long id) {
        return aiApiConfigMapper.deleteAiApiConfigById(id);
    }

    @Override
    public String checkConfigNameUnique(AiApiConfig aiApiConfig) {
        // 新增时
        if (aiApiConfig.getId() == null) {
            int count = aiApiConfigMapper.checkConfigNameUnique(
                    aiApiConfig.getFactoryId(),
                    aiApiConfig.getConfigName(),
                    null
            );
            return count > 0 ? "1" : "0";
        }

        // 修改时
        AiApiConfig info = aiApiConfigMapper.selectAiApiConfigById(aiApiConfig.getId());
        if (info != null && !info.getConfigName().equals(aiApiConfig.getConfigName())) {
            int count = aiApiConfigMapper.checkConfigNameUnique(
                    aiApiConfig.getFactoryId(),
                    aiApiConfig.getConfigName(),
                    aiApiConfig.getId()
            );
            return count > 0 ? "1" : "0";
        }
        return "0";
    }

    @Override
    public String decryptApiKey(String encryptedKey) {
        try {
            return encryptor.decrypt(encryptedKey);
        } catch (Exception e) {
            return encryptedKey;  // 解密失败，返回原值
        }
    }

    @Override
    public String encryptApiKey(String plainKey) {
        try {
            if (StringUtils.isEmpty(plainKey)) {
                return "";
            }
            // 直接加密，Jasypt会返回加密后的字符串
            String encrypted = encryptor.encrypt(plainKey);
            // 添加 ENC() 前缀
            if (!encrypted.startsWith("ENC(")) {
                encrypted = "ENC(" + encrypted + ")";
            }
            log.debug("API密钥加密成功，长度: {}", encrypted.length());
            return encrypted;
        } catch (Exception e) {
            log.error("API密钥加密失败", e);
            return plainKey;
        }
    }
}