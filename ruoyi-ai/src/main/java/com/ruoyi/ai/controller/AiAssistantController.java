package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.service.IAiAssistantService;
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
 * 助手管理Controller
 */
@RestController
@RequestMapping("/ai/assistant")
public class AiAssistantController extends BaseController {

    @Autowired
    private IAiAssistantService aiAssistantService;

    /**
     * 查询助手列表
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:list')")
    @GetMapping("/list")
    public TableDataInfo list(AiAssistant aiAssistant) {
        startPage();
        List<AiAssistant> list = aiAssistantService.selectAiAssistantList(aiAssistant);
        return getDataTable(list);
    }

    /**
     * 查询所有启用的助手（用于下拉框）
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:list')")
    @GetMapping("/enabled")
    public AjaxResult enabledList() {
        List<AiAssistant> list = aiAssistantService.selectAllEnabledAssistant();
        return success(list);
    }

    /**
     * 导出助手列表
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:export')")
    @Log(title = "助手管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AiAssistant aiAssistant) {
        List<AiAssistant> list = aiAssistantService.selectAiAssistantList(aiAssistant);
        ExcelUtil<AiAssistant> util = new ExcelUtil<>(AiAssistant.class);
        util.exportExcel(response, list, "助手数据");
    }

    /**
     * 获取助手详细信息
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(aiAssistantService.selectAiAssistantById(id));
    }

    /**
     * 根据编码获取助手详细信息
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:query')")
    @GetMapping("/code/{code}")
    public AjaxResult getInfoByCode(@PathVariable("code") String code) {
        return success(aiAssistantService.selectAiAssistantByCode(code));
    }

    /**
     * 新增助手
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:add')")
    @Log(title = "助手管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AiAssistant aiAssistant) {
        // 校验编码唯一性
        if ("1".equals(aiAssistantService.checkAssistantCodeUnique(aiAssistant))) {
            return error("新增助手'" + aiAssistant.getAssistantName() + "'失败，助手编码已存在");
        }
        return toAjax(aiAssistantService.insertAiAssistant(aiAssistant));
    }

    /**
     * 修改助手
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:edit')")
    @Log(title = "助手管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AiAssistant aiAssistant) {
        // 校验编码唯一性
        if ("1".equals(aiAssistantService.checkAssistantCodeUnique(aiAssistant))) {
            return error("修改助手'" + aiAssistant.getAssistantName() + "'失败，助手编码已存在");
        }
        return toAjax(aiAssistantService.updateAiAssistant(aiAssistant));
    }

    /**
     * 修改助手状态
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:edit')")
    @Log(title = "助手管理", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestBody AiAssistant aiAssistant) {
        return toAjax(aiAssistantService.updateAssistantStatus(aiAssistant.getId(), aiAssistant.getEnabled()));
    }

    /**
     * 删除助手
     */
    @PreAuthorize("@ss.hasPermi('ai:assistant:remove')")
    @Log(title = "助手管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(aiAssistantService.deleteAiAssistantByIds(ids));
    }
}