package com.ruoyi.ai.service;

import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 对话消息Service接口
 */
public interface IAiChatMessageService {

    // ========== 基础操作 ==========

    /**
     * 保存对话消息
     */
    int saveMessage(AiChatMessage message);

    /**
     * 获取会话历史消息
     */
    List<AiChatMessage> getSessionMessages(String sessionId, String tableName, int limit);

    // ========== 会话管理 ==========

    /**
     * 获取用户的会话列表
     */
    List<AiChatSession> getUserSessions(Long userId, String tableName);

    /**
     * 获取助手的会话列表
     */
    List<AiChatSession> getAssistantSessions(Long assistantId, String tableName);

    /**
     * 获取会话详情（包含消息）
     */
    AiChatSession getSessionDetail(String sessionId, String tableName);

    // ========== 统计报表 ==========

    /**
     * 统计每日Token使用量
     */
    List<Map<String, Object>> dailyTokenStats(String tableName, Date startTime, Date endTime, Long assistantId);

    /**
     * 统计API调用情况
     */
    List<Map<String, Object>> apiCallStats(String tableName, Date startTime, Date endTime);

    /**
     * 统计总费用
     */
    double totalCost(String tableName, Date startTime, Date endTime);

    // ========== 数据清理 ==========

    /**
     * 清理过期数据
     */
    int cleanExpiredMessages(int daysToKeep, Integer limit);

    /**
     * 清理指定会话的消息
     */
    int clearSessionMessages(String sessionId);

    // ========== 分表管理 ==========

    /**
     * 创建下个月的分表
     */
    void createNextMonthTable();

    /**
     * 获取所有分表
     */
    List<String> getAllTables();

    /**
     * 归档旧数据
     */
    boolean archiveOldData(String sourceTable, String targetTable, Date beforeDate);

}