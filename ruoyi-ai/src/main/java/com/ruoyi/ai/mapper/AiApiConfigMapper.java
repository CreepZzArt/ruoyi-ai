package com.ruoyi.ai.mapper;

import com.ruoyi.ai.domain.AiApiConfig;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * API配置Mapper接口
 */
public interface AiApiConfigMapper {

    /**
     * 查询API配置
     */
    public AiApiConfig selectAiApiConfigById(Long id);

    /**
     * 查询API配置列表
     */
    public List<AiApiConfig> selectAiApiConfigList(AiApiConfig aiApiConfig);

    /**
     * 查询厂商下所有可用的API配置
     */
    public List<AiApiConfig> selectAvailableByFactoryId(@Param("factoryId") Long factoryId);

    /**
     * 新增API配置
     */
    public int insertAiApiConfig(AiApiConfig aiApiConfig);

    /**
     * 修改API配置
     */
    public int updateAiApiConfig(AiApiConfig aiApiConfig);

    /**
     * 删除API配置
     */
    public int deleteAiApiConfigById(Long id);

    /**
     * 批量删除API配置
     */
    public int deleteAiApiConfigByIds(String[] ids);

    /**
     * 根据厂商ID删除API配置
     */
    public int deleteAiApiConfigByFactoryId(Long factoryId);

    /**
     * 校验配置名称是否唯一
     */
    public int checkConfigNameUnique(@Param("factoryId") Long factoryId,
                                     @Param("configName") String configName,
                                     @Param("id") Long id);
}