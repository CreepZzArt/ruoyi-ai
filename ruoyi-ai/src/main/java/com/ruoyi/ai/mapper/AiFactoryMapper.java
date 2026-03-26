package com.ruoyi.ai.mapper;

import com.ruoyi.ai.domain.AiFactory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * AI厂商Mapper接口
 */
public interface AiFactoryMapper {

    /**
     * 查询厂商
     *
     * @param id 厂商ID
     * @return 厂商
     */
    public AiFactory selectAiFactoryById(Long id);

    /**
     * 根据编码查询厂商
     *
     * @param factoryCode 厂商编码
     * @return 厂商
     */
    public AiFactory selectAiFactoryByCode(@Param("factoryCode") String factoryCode);

    /**
     * 查询厂商列表
     *
     * @param aiFactory 厂商信息
     * @return 厂商集合
     */
    public List<AiFactory> selectAiFactoryList(AiFactory aiFactory);

    /**
     * 查询所有正常状态的厂商
     *
     * @return 厂商列表
     */
    public List<AiFactory> selectAllEnabledFactory();

    /**
     * 新增厂商
     *
     * @param aiFactory 厂商信息
     * @return 结果
     */
    public int insertAiFactory(AiFactory aiFactory);

    /**
     * 修改厂商
     *
     * @param aiFactory 厂商信息
     * @return 结果
     */
    public int updateAiFactory(AiFactory aiFactory);

    /**
     * 删除厂商
     *
     * @param id 厂商ID
     * @return 结果
     */
    public int deleteAiFactoryById(Long id);

    /**
     * 批量删除厂商
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteAiFactoryByIds(String[] ids);

    /**
     * 校验厂商编码是否唯一
     *
     * @param factoryCode 厂商编码
     * @return 结果
     */
    public int checkFactoryCodeUnique(@Param("factoryCode") String factoryCode);
}