package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiModel;
import com.ruoyi.ai.service.IAiModelService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 模型管理Controller
 */
@RestController
@RequestMapping("/ai/model")
public class AiModelController extends BaseController {

    @Autowired
    private IAiModelService aiModelService;

    /**
     * 查询模型列表
     */
    @PreAuthorize("@ss.hasPermi('ai:model:list')")
    @GetMapping("/list")
    public TableDataInfo list(AiModel aiModel) {
        startPage();
        List<AiModel> list = aiModelService.selectAiModelList(aiModel);
        return getDataTable(list);
    }

    /**
     * 根据厂商ID查询模型列表（用于下拉框）
     */
    @PreAuthorize("@ss.hasPermi('ai:model:list')")
    @GetMapping("/listByFactory/{factoryId}")
    public AjaxResult listByFactory(@PathVariable Long factoryId) {
        List<AiModel> list = aiModelService.selectModelsByFactoryId(factoryId);
        return success(list);
    }

    /**
     * 导出模型列表
     */
    @PreAuthorize("@ss.hasPermi('ai:model:export')")
    @Log(title = "模型管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AiModel aiModel) {
        List<AiModel> list = aiModelService.selectAiModelList(aiModel);
        ExcelUtil<AiModel> util = new ExcelUtil<>(AiModel.class);
        util.exportExcel(response, list, "模型数据");
    }

    /**
     * 获取模型详细信息
     */
    @PreAuthorize("@ss.hasPermi('ai:model:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(aiModelService.selectAiModelById(id));
    }

    /**
     * 新增模型
     */
    @PreAuthorize("@ss.hasPermi('ai:model:add')")
    @Log(title = "模型管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AiModel aiModel) {
        // 校验编码唯一性
        if ("1".equals(aiModelService.checkModelCodeUnique(aiModel))) {
            return error("新增模型'" + aiModel.getModelName() + "'失败，模型编码已存在");
        }
        return toAjax(aiModelService.insertAiModel(aiModel));
    }

    /**
     * 修改模型
     */
    @PreAuthorize("@ss.hasPermi('ai:model:edit')")
    @Log(title = "模型管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AiModel aiModel) {
        // 校验编码唯一性
        if ("1".equals(aiModelService.checkModelCodeUnique(aiModel))) {
            return error("修改模型'" + aiModel.getModelName() + "'失败，模型编码已存在");
        }
        return toAjax(aiModelService.updateAiModel(aiModel));
    }

    /**
     * 删除模型
     */
    @PreAuthorize("@ss.hasPermi('ai:model:remove')")
    @Log(title = "模型管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(aiModelService.deleteAiModelByIds(ids));
    }
}