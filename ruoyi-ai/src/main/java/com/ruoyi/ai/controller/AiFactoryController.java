package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiFactory;
import com.ruoyi.ai.service.IAiFactoryService;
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
 * 厂商管理Controller
 */
@RestController
@RequestMapping("/ai/factory")
public class AiFactoryController extends BaseController {

    @Autowired
    private IAiFactoryService aiFactoryService;

    /**
     * 查询厂商列表
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:list')")
    @GetMapping("/list")
    public TableDataInfo list(AiFactory aiFactory) {
        startPage();
        List<AiFactory> list = aiFactoryService.selectAiFactoryList(aiFactory);
        return getDataTable(list);
    }

    /**
     * 导出厂商列表
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:export')")
    @Log(title = "厂商管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AiFactory aiFactory) {
        List<AiFactory> list = aiFactoryService.selectAiFactoryList(aiFactory);
        ExcelUtil<AiFactory> util = new ExcelUtil<>(AiFactory.class);
        util.exportExcel(response, list, "厂商数据");
    }

    /**
     * 获取厂商详细信息
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(aiFactoryService.selectAiFactoryById(id));
    }

    /**
     * 新增厂商
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:add')")
    @Log(title = "厂商管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AiFactory aiFactory) {
        // 校验编码唯一性
        if ("1".equals(aiFactoryService.checkFactoryCodeUnique(aiFactory))) {
            return error("新增厂商'" + aiFactory.getFactoryName() + "'失败，厂商编码已存在");
        }
        return toAjax(aiFactoryService.insertAiFactory(aiFactory));
    }

    /**
     * 修改厂商
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:edit')")
    @Log(title = "厂商管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AiFactory aiFactory) {
        // 校验编码唯一性
        if ("1".equals(aiFactoryService.checkFactoryCodeUnique(aiFactory))) {
            return error("修改厂商'" + aiFactory.getFactoryName() + "'失败，厂商编码已存在");
        }
        return toAjax(aiFactoryService.updateAiFactory(aiFactory));
    }

    /**
     * 删除厂商
     */
    @PreAuthorize("@ss.hasPermi('ai:factory:remove')")
    @Log(title = "厂商管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(aiFactoryService.deleteAiFactoryByIds(ids));
    }
}