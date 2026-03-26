package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiAssistant;
import java.util.List;

/**
 * 助手管理Service接口
 */
public interface IAiAssistantService {

    /**
     * 查询助手
     */
    AiAssistant selectAiAssistantById(Long id);

    /**
     * 根据编码查询助手
     */
    AiAssistant selectAiAssistantByCode(String assistantCode);

    /**
     * 查询助手列表
     */
    List<AiAssistant> selectAiAssistantList(AiAssistant aiAssistant);

    /**
     * 查询所有启用的助手
     */
    List<AiAssistant> selectAllEnabledAssistant();

    /**
     * 新增助手
     */
    int insertAiAssistant(AiAssistant aiAssistant);

    /**
     * 修改助手
     */
    int updateAiAssistant(AiAssistant aiAssistant);

    /**
     * 批量删除助手
     */
    int deleteAiAssistantByIds(Long[] ids);

    /**
     * 删除助手信息
     */
    int deleteAiAssistantById(Long id);

    /**
     * 校验助手编码是否唯一
     */
    String checkAssistantCodeUnique(AiAssistant aiAssistant);

    /**
     * 更新助手状态
     */
    int updateAssistantStatus(Long id, String enabled);
}