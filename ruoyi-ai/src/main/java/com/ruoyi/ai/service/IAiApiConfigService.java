package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiApiConfig;
import java.util.List;

/**
 * API配置Service接口
 */
public interface IAiApiConfigService {

    /**
     * 查询API配置
     */
    AiApiConfig selectAiApiConfigById(Long id);

    /**
     * 查询API配置列表
     */
    List<AiApiConfig> selectAiApiConfigList(AiApiConfig aiApiConfig);

    /**
     * 查询厂商下可用的API配置
     */
    List<AiApiConfig> selectAvailableByFactoryId(Long factoryId);

    /**
     * 获取可用的API配置（带轮询）
     */
    AiApiConfig getAvailableConfig(Long factoryId);

    /**
     * 新增API配置
     */
    int insertAiApiConfig(AiApiConfig aiApiConfig);

    /**
     * 修改API配置
     */
    int updateAiApiConfig(AiApiConfig aiApiConfig);

    /**
     * 批量删除API配置
     */
    int deleteAiApiConfigByIds(Long[] ids);

    /**
     * 删除API配置信息
     */
    int deleteAiApiConfigById(Long id);

    /**
     * 校验配置名称是否唯一
     */
    String checkConfigNameUnique(AiApiConfig aiApiConfig);

    /**
     * 解密API密钥
     */
    String decryptApiKey(String encryptedKey);

    /**
     * 加密API密钥
     */
    String encryptApiKey(String plainKey);
}