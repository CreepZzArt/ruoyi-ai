package com.ruoyi.ai.mapper;

import com.ruoyi.ai.domain.AiModel;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * AI模型Mapper接口
 */
public interface AiModelMapper {

    /**
     * 查询模型
     */
    public AiModel selectAiModelById(Long id);

    /**
     * 根据厂商ID和模型编码查询模型
     */
    public AiModel selectAiModelByCode(@Param("factoryId") Long factoryId,
                                       @Param("modelCode") String modelCode);

    /**
     * 查询模型列表
     */
    public List<AiModel> selectAiModelList(AiModel aiModel);

    /**
     * 根据厂商ID查询模型
     */
    public List<AiModel> selectModelsByFactoryId(Long factoryId);

    /**
     * 新增模型
     */
    public int insertAiModel(AiModel aiModel);

    /**
     * 修改模型
     */
    public int updateAiModel(AiModel aiModel);

    /**
     * 删除模型
     */
    public int deleteAiModelById(Long id);

    /**
     * 批量删除模型
     */
    public int deleteAiModelByIds(String[] ids);

    /**
     * 根据厂商ID删除模型
     */
    public int deleteAiModelByFactoryId(Long factoryId);

    /**
     * 校验模型编码是否唯一
     */
    public int checkModelCodeUnique(@Param("factoryId") Long factoryId,
                                    @Param("modelCode") String modelCode,
                                    @Param("id") Long id);
}