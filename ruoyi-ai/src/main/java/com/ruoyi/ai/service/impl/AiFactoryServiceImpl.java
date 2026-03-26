package com.ruoyi.ai.service.impl;

import com.ruoyi.ai.domain.AiFactory;
import com.ruoyi.ai.mapper.AiFactoryMapper;
import com.ruoyi.ai.service.IAiFactoryService;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * AI厂商Service业务层处理
 */
@Service
public class AiFactoryServiceImpl implements IAiFactoryService {

    @Autowired
    private AiFactoryMapper aiFactoryMapper;

    @Override
    public AiFactory selectAiFactoryById(Long id) {
        return aiFactoryMapper.selectAiFactoryById(id);
    }

    @Override
    public List<AiFactory> selectAiFactoryList(AiFactory aiFactory) {
        return aiFactoryMapper.selectAiFactoryList(aiFactory);
    }

    @Override
    public int insertAiFactory(AiFactory aiFactory) {
        aiFactory.setCreateTime(DateUtils.getNowDate());
        return aiFactoryMapper.insertAiFactory(aiFactory);
    }

    @Override
    public int updateAiFactory(AiFactory aiFactory) {
        aiFactory.setUpdateTime(DateUtils.getNowDate());
        return aiFactoryMapper.updateAiFactory(aiFactory);
    }

    @Override
    public int deleteAiFactoryByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return 0;
        }
        // 转换为 String 数组
        String[] strIds = Arrays.stream(ids)
                .map(String::valueOf)
                .toArray(String[]::new);
        return aiFactoryMapper.deleteAiFactoryByIds(strIds);
    }

    @Override
    public int deleteAiFactoryById(Long id) {
        return aiFactoryMapper.deleteAiFactoryById(id);
    }

    @Override
    public String checkFactoryCodeUnique(AiFactory aiFactory) {
        AiFactory info = aiFactoryMapper.selectAiFactoryByCode(aiFactory.getFactoryCode());
        if (info != null && !info.getId().equals(aiFactory.getId())) {
            return "1"; // 不唯一
        }
        return "0"; // 唯一
    }
}