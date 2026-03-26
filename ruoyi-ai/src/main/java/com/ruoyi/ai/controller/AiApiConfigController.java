package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiApiConfig;
import com.ruoyi.ai.service.IAiApiConfigService;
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
 * API配置Controller
 */
@RestController
@RequestMapping("/ai/apiconfig")
public class AiApiConfigController extends BaseController {

    @Autowired
    private IAiApiConfigService aiApiConfigService;

    /**
     * 查询API配置列表
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:list')")
    @GetMapping("/list")
    public TableDataInfo list(AiApiConfig aiApiConfig) {
        startPage();
        List<AiApiConfig> list = aiApiConfigService.selectAiApiConfigList(aiApiConfig);
        return getDataTable(list);
    }

    /**
     * 根据厂商ID查询可用的API配置（用于下拉框）
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:list')")
    @GetMapping("/available/{factoryId}")
    public AjaxResult available(@PathVariable Long factoryId) {
        List<AiApiConfig> list = aiApiConfigService.selectAvailableByFactoryId(factoryId);
        return success(list);
    }

    /**
     * 导出API配置列表
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:export')")
    @Log(title = "API配置", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AiApiConfig aiApiConfig) {
        List<AiApiConfig> list = aiApiConfigService.selectAiApiConfigList(aiApiConfig);
        ExcelUtil<AiApiConfig> util = new ExcelUtil<>(AiApiConfig.class);
        util.exportExcel(response, list, "API配置数据");
    }

    /**
     * 获取API配置详细信息
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(aiApiConfigService.selectAiApiConfigById(id));
    }

    /**
     * 新增API配置
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:add')")
    @Log(title = "API配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AiApiConfig aiApiConfig) {
        // 校验名称唯一性
        if ("1".equals(aiApiConfigService.checkConfigNameUnique(aiApiConfig))) {
            return error("新增配置'" + aiApiConfig.getConfigName() + "'失败，配置名称已存在");
        }
        return toAjax(aiApiConfigService.insertAiApiConfig(aiApiConfig));
    }

    /**
     * 修改API配置
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:edit')")
    @Log(title = "API配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AiApiConfig aiApiConfig) {
        // 校验名称唯一性
        if ("1".equals(aiApiConfigService.checkConfigNameUnique(aiApiConfig))) {
            return error("修改配置'" + aiApiConfig.getConfigName() + "'失败，配置名称已存在");
        }
        return toAjax(aiApiConfigService.updateAiApiConfig(aiApiConfig));
    }

    /**
     * 删除API配置
     */
    @PreAuthorize("@ss.hasPermi('ai:apiconfig:remove')")
    @Log(title = "API配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(aiApiConfigService.deleteAiApiConfigByIds(ids));
    }
}