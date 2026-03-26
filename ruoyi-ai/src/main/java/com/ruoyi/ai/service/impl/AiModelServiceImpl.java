package com.ruoyi.ai.service.impl;

import com.ruoyi.ai.domain.AiModel;
import com.ruoyi.ai.mapper.AiModelMapper;
import com.ruoyi.ai.service.IAiModelService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

/**
 * AI模型Service业务层处理
 */
@Service
public class AiModelServiceImpl implements IAiModelService {

    @Autowired
    private AiModelMapper aiModelMapper;

    @Override
    public AiModel selectAiModelById(Long id) {
        return aiModelMapper.selectAiModelById(id);
    }

    @Override
    public List<AiModel> selectAiModelList(AiModel aiModel) {
        return aiModelMapper.selectAiModelList(aiModel);
    }

    @Override
    public List<AiModel> selectModelsByFactoryId(Long factoryId) {
        return aiModelMapper.selectModelsByFactoryId(factoryId);
    }

    @Override
    public int insertAiModel(AiModel aiModel) {
        aiModel.setCreateTime(DateUtils.getNowDate());
        return aiModelMapper.insertAiModel(aiModel);
    }

    @Override
    public int updateAiModel(AiModel aiModel) {
        aiModel.setUpdateTime(DateUtils.getNowDate());
        return aiModelMapper.updateAiModel(aiModel);
    }

    @Override
    public int deleteAiModelByIds(Long[] ids) {
        String[] strIds = Arrays.stream(ids)
                .map(String::valueOf)
                .toArray(String[]::new);
        return aiModelMapper.deleteAiModelByIds(strIds);
    }

    @Override
    public int deleteAiModelById(Long id) {
        return aiModelMapper.deleteAiModelById(id);
    }

    @Override
    public String checkModelCodeUnique(AiModel aiModel) {
        // 新增时
        if (aiModel.getId() == null) {
            int count = aiModelMapper.checkModelCodeUnique(
                    aiModel.getFactoryId(),
                    aiModel.getModelCode(),
                    null
            );
            return count > 0 ? "1" : "0";
        }

        // 修改时
        AiModel info = aiModelMapper.selectAiModelByCode(
                aiModel.getFactoryId(),
                aiModel.getModelCode()
        );
        if (info != null && !info.getId().equals(aiModel.getId())) {
            return "1";
        }
        return "0";
    }
}