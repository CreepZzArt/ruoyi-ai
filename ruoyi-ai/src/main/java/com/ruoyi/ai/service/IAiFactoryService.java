package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiFactory;
import java.util.List;

/**
 * AI厂商Service接口
 */
public interface IAiFactoryService {

    /**
     * 查询厂商
     */
    AiFactory selectAiFactoryById(Long id);

    /**
     * 查询厂商列表
     */
    List<AiFactory> selectAiFactoryList(AiFactory aiFactory);

    /**
     * 新增厂商
     */
    int insertAiFactory(AiFactory aiFactory);

    /**
     * 修改厂商
     */
    int updateAiFactory(AiFactory aiFactory);

    /**
     * 批量删除厂商
     */
    int deleteAiFactoryByIds(Long[] ids);

    /**
     * 删除厂商信息
     */
    int deleteAiFactoryById(Long id);

    /**
     * 校验厂商编码是否唯一
     */
    String checkFactoryCodeUnique(AiFactory aiFactory);
}