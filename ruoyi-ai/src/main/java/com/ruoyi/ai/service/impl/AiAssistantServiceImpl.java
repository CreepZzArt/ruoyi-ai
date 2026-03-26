package com.ruoyi.ai.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.mapper.AiAssistantMapper;
import com.ruoyi.ai.service.AiChatService;
import com.ruoyi.ai.service.IAiAssistantService;
import com.ruoyi.common.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 助手管理Service业务层处理
 */
@Service
public class AiAssistantServiceImpl implements IAiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);

    @Autowired
    private AiAssistantMapper aiAssistantMapper;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Autowired
    private AiChatService aiChatService;

    // 或者自己创建一个
    private final Cache<String, AiAssistant> localCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    @Override
    public AiAssistant selectAiAssistantById(Long id) {
        return aiAssistantMapper.selectAiAssistantById(id);
    }

    @Override
    public AiAssistant selectAiAssistantByCode(String assistantCode) {
        return aiAssistantMapper.selectAiAssistantByCode(assistantCode);
    }

    @Override
    public List<AiAssistant> selectAiAssistantList(AiAssistant aiAssistant) {
        return aiAssistantMapper.selectAiAssistantList(aiAssistant);
    }

    @Override
    public List<AiAssistant> selectAllEnabledAssistant() {
        return aiAssistantMapper.selectAllEnabledAssistant();
    }

    @Override
    public int insertAiAssistant(AiAssistant aiAssistant) {
        // 设置默认值
        if (aiAssistant.getEnabled() == null) {
            aiAssistant.setEnabled("0"); // 默认开启
        }
        if (aiAssistant.getMaxTokens() == null) {
            aiAssistant.setMaxTokens(2000); // 默认2000
        }
        if (aiAssistant.getTemperature() == null) {
            aiAssistant.setTemperature(new java.math.BigDecimal("0.7")); // 默认0.7
        }
        aiAssistant.setCreateTime(DateUtils.getNowDate());
        return aiAssistantMapper.insertAiAssistant(aiAssistant);
    }

    @Override
    @Transactional
    public int updateAiAssistant(AiAssistant aiAssistant) {
        aiAssistant.setUpdateTime(DateUtils.getNowDate());
        int result = aiAssistantMapper.updateAiAssistant(aiAssistant);

        if (result > 0) {
            String cacheKey = "ai:assistant:" + aiAssistant.getAssistantCode();

            // 清除Redis缓存
            redisTemplate.delete(cacheKey);

            // 调用AiChatService的方法清除Caffeine缓存
            aiChatService.clearAssistantCache(aiAssistant.getAssistantCode());

            log.info("助手配置已更新，所有缓存已清除: {}", aiAssistant.getAssistantCode());
        }

        return result;
    }

    @Override
    public int deleteAiAssistantByIds(Long[] ids) {
        String[] strIds = Arrays.stream(ids)
                .map(String::valueOf)
                .toArray(String[]::new);
        return aiAssistantMapper.deleteAiAssistantByIds(strIds);
    }

    @Override
    public int deleteAiAssistantById(Long id) {
        return aiAssistantMapper.deleteAiAssistantById(id);
    }

    @Override
    public String checkAssistantCodeUnique(AiAssistant aiAssistant) {
        // 新增时
        if (aiAssistant.getId() == null) {
            int count = aiAssistantMapper.checkAssistantCodeUnique(aiAssistant.getAssistantCode());
            return count > 0 ? "1" : "0";
        }

        // 修改时
        AiAssistant info = aiAssistantMapper.selectAiAssistantByCode(aiAssistant.getAssistantCode());
        if (info != null && !info.getId().equals(aiAssistant.getId())) {
            return "1";
        }
        return "0";
    }

    @Override
    public int updateAssistantStatus(Long id, String enabled) {
        return aiAssistantMapper.updateAssistantStatus(id, enabled);
    }
}