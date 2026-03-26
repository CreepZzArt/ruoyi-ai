package com.ruoyi.ai.mapper;

import com.ruoyi.ai.domain.AiAssistant;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 助手管理Mapper接口
 */
public interface AiAssistantMapper {

    /**
     * 查询助手
     */
    public AiAssistant selectAiAssistantById(Long id);

    /**
     * 根据编码查询助手
     */
    public AiAssistant selectAiAssistantByCode(@Param("assistantCode") String assistantCode);

    /**
     * 查询助手列表
     */
    public List<AiAssistant> selectAiAssistantList(AiAssistant aiAssistant);

    /**
     * 查询所有启用的助手
     */
    public List<AiAssistant> selectAllEnabledAssistant();

    /**
     * 新增助手
     */
    public int insertAiAssistant(AiAssistant aiAssistant);

    /**
     * 修改助手
     */
    public int updateAiAssistant(AiAssistant aiAssistant);

    /**
     * 删除助手
     */
    public int deleteAiAssistantById(Long id);

    /**
     * 批量删除助手
     */
    public int deleteAiAssistantByIds(String[] ids);

    /**
     * 校验助手编码是否唯一
     */
    public int checkAssistantCodeUnique(@Param("assistantCode") String assistantCode);

    /**
     * 更新助手状态
     */
    public int updateAssistantStatus(@Param("id") Long id, @Param("enabled") String enabled);
}