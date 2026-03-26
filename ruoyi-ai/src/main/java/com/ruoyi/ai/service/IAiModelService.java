package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiModel;
import java.util.List;

/**
 * AI模型Service接口
 */
public interface IAiModelService {

    /**
     * 查询模型
     */
    AiModel selectAiModelById(Long id);

    /**
     * 查询模型列表
     */
    List<AiModel> selectAiModelList(AiModel aiModel);

    /**
     * 根据厂商ID查询模型
     */
    List<AiModel> selectModelsByFactoryId(Long factoryId);

    /**
     * 新增模型
     */
    int insertAiModel(AiModel aiModel);

    /**
     * 修改模型
     */
    int updateAiModel(AiModel aiModel);

    /**
     * 批量删除模型
     */
    int deleteAiModelByIds(Long[] ids);

    /**
     * 删除模型信息
     */
    int deleteAiModelById(Long id);

    /**
     * 校验模型编码是否唯一
     */
    String checkModelCodeUnique(AiModel aiModel);
}