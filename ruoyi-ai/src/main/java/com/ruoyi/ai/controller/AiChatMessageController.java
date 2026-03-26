package com.ruoyi.ai.controller;

import com.ruoyi.ai.manager.TableShardingStrategy;
import com.ruoyi.ai.service.IAiChatMessageService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 对话消息管理Controller
 */
@RestController
@RequestMapping("/ai/chat/message")
public class AiChatMessageController extends BaseController {

    @Autowired
    private IAiChatMessageService chatMessageService;

    private static final Logger log = LoggerFactory.getLogger(AiChatMessageController.class);


    @Autowired
    private TableShardingStrategy shardingStrategy;  // 添加这行

    /**
     * 获取会话历史
     */
    @PreAuthorize("@ss.hasPermi('ai:chat:query')")
    @GetMapping("/history/{sessionId}")
    public AjaxResult getHistory(@PathVariable String sessionId) {
        String tableName = "ai_chat_message_2026_03"; // 动态获取
        return success(chatMessageService.getSessionMessages(sessionId, tableName, 50));
    }

    /**
     * 获取用户会话列表
     */
    @PreAuthorize("@ss.hasPermi('ai:chat:query')")
    @GetMapping("/sessions")
    public AjaxResult getUserSessions() {
        String tableName = "ai_chat_message_2026_03";
        return success(chatMessageService.getUserSessions(getUserId(), tableName));
    }

    /**
     * 统计Token使用量
     */
    @PreAuthorize("@ss.hasPermi('ai:monitor:stats')")
    @GetMapping("/stats/tokens")
    public AjaxResult tokenStats(
            @RequestParam(required = false) String tableName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime,
            @RequestParam(required = false) Long assistantId) {

        try {
            // 参数校验和默认值处理
            if (StringUtils.isEmpty(tableName)) {
                // 如果没有指定表名，使用当前月份的表
                tableName = shardingStrategy.getCurrentMonthTable();
            }

            // 如果没有指定时间范围，默认查询最近7天
            if (startTime == null) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, -7);
                startTime = cal.getTime();
            }
            if (endTime == null) {
                endTime = new Date();
            }

            // 确保开始时间不大于结束时间
            if (startTime.after(endTime)) {
                return error("开始时间不能大于结束时间");
            }

            List<Map<String, Object>> result = chatMessageService.dailyTokenStats(
                    tableName, startTime, endTime, assistantId);
            return success(result);

        } catch (Exception e) {
            log.error("统计Token使用量失败", e);
            return error("统计失败：" + e.getMessage());
        }
    }

    /**
     * 统计总费用
     */
    /**
     * 统计总费用
     */
    @PreAuthorize("@ss.hasPermi('ai:monitor:stats')")
    @GetMapping("/stats/cost")
    public AjaxResult totalCost(
            @RequestParam(required = false) String tableName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {

        try {
            // 参数校验和默认值处理
            if (StringUtils.isEmpty(tableName)) {
                tableName = shardingStrategy.getCurrentMonthTable();
            }

            if (startTime == null) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_MONTH, -7);
                startTime = cal.getTime();
            }
            if (endTime == null) {
                endTime = new Date();
            }

            double totalCost = chatMessageService.totalCost(tableName, startTime, endTime);

            Map<String, Object> result = new HashMap<>();
            result.put("totalCost", totalCost);
            result.put("tableName", tableName);
            result.put("startTime", startTime);
            result.put("endTime", endTime);

            return success(result);

        } catch (Exception e) {
            log.error("统计总费用失败", e);
            return error("统计失败：" + e.getMessage());
        }
    }

    /**
     * 创建下个月分表（定时任务调用）
     */
    @PreAuthorize("@ss.hasPermi('ai:admin')")
    @PostMapping("/create-next-table")
    public AjaxResult createNextMonthTable() {
        chatMessageService.createNextMonthTable();
        return success("分表创建任务已执行");
    }

    /**
     * 获取所有分表
     */
    @PreAuthorize("@ss.hasPermi('ai:admin')")
    @GetMapping("/tables")
    public AjaxResult listTables() {
        return success(chatMessageService.getAllTables());
    }
}