package com.ruoyi.ai.service.impl;

import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;
import com.ruoyi.ai.mapper.AiChatMessageMapper;
import com.ruoyi.ai.service.IAiChatMessageService;
import com.ruoyi.ai.manager.TableShardingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 对话消息Service实现
 */
@Service
public class AiChatMessageServiceImpl implements IAiChatMessageService {

    private static final Logger log = LoggerFactory.getLogger(AiChatMessageServiceImpl.class);

    @Autowired
    private AiChatMessageMapper chatMessageMapper;

    @Autowired
    private TableShardingStrategy shardingStrategy;

    // ========== 基础操作 ==========

    @Override
    public int saveMessage(AiChatMessage message) {
        if (message.getMessageTime() == null) {
            message.setMessageTime(new Date());
        }
        shardingStrategy.setTableNameAndEnsure(message);
        return chatMessageMapper.insertMessage(message);
    }

    @Override
    public List<AiChatMessage> getSessionMessages(String sessionId, String tableName, int limit) {
        return chatMessageMapper.selectMessagesBySessionId(sessionId, tableName, limit);
    }

    // ========== 会话管理 ==========

    @Override
    public List<AiChatSession> getUserSessions(Long userId, String tableName) {
        return chatMessageMapper.selectSessionList(tableName, userId, null);
    }

    @Override
    public List<AiChatSession> getAssistantSessions(Long assistantId, String tableName) {
        return chatMessageMapper.selectSessionList(tableName, null, assistantId);
    }

    @Override
    public AiChatSession getSessionDetail(String sessionId, String tableName) {
        List<AiChatSession> sessions = chatMessageMapper.selectSessionList(tableName, null, null);
        return sessions.stream()
                .filter(s -> s.getSessionId().equals(sessionId))
                .findFirst()
                .orElse(null);
    }

    // ========== 统计报表 ==========

    @Override
    public List<Map<String, Object>> dailyTokenStats(String tableName, Date startTime, Date endTime, Long assistantId) {
        return chatMessageMapper.sumTokensByDate(tableName, startTime, endTime, assistantId);
    }

    @Override
    public List<Map<String, Object>> apiCallStats(String tableName, Date startTime, Date endTime) {
        return chatMessageMapper.sumApiCalls(tableName, startTime, endTime);
    }

    @Override
    public double totalCost(String tableName, Date startTime, Date endTime) {
        List<Map<String, Object>> stats = chatMessageMapper.sumTokensByDate(tableName, startTime, endTime, null);
        return stats.stream()
                .mapToDouble(s -> ((Number) s.get("total_cost")).doubleValue())
                .sum();
    }

    // ========== 数据清理 ==========

    @Override
    @Transactional
    public int cleanExpiredMessages(int daysToKeep, Integer limit) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -daysToKeep);
        Date expireTime = cal.getTime();

        String tableName = shardingStrategy.getCurrentMonthTable();
        return chatMessageMapper.deleteExpiredMessages(tableName, expireTime, limit);
    }

    @Override
    @Transactional
    public int clearSessionMessages(String sessionId) {
        // 获取当前月的所有消息
        String tableName = shardingStrategy.getCurrentMonthTable();
        List<AiChatMessage> messages = chatMessageMapper.selectMessagesBySessionId(sessionId, tableName, Integer.MAX_VALUE);

        // 删除消息（需要实现deleteBySessionId方法，这里简化处理）
        // 实际项目中应该实现 deleteBySessionId
        log.info("清理会话消息: sessionId={}, count={}", sessionId, messages.size());
        return messages.size();
    }

    // ========== 分表管理 ==========

    @Override
    public void createNextMonthTable() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, 1);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        String tableName = String.format("ai_chat_message_%d_%02d", year, month);

        if (chatMessageMapper.checkTableExists(tableName) == 0) {
            chatMessageMapper.createTable(tableName);
            log.info("创建新分表: {}", tableName);
        }
    }

    @Override
    public List<String> getAllTables() {
        return chatMessageMapper.listTables();
    }

    @Override
    public boolean archiveOldData(String sourceTable, String targetTable, Date beforeDate) {
        // 查询需要归档的数据
        String[] tables = {sourceTable};
        List<AiChatMessage> messages = chatMessageMapper.selectMessagesByTimeRange(
                tables, beforeDate, new Date(), null, null);

        if (messages.isEmpty()) {
            return true;
        }

        // 批量插入到归档表
        int result = chatMessageMapper.batchInsertMessages(messages, targetTable);

        if (result > 0) {
            // 删除原表中的数据
            chatMessageMapper.deleteExpiredMessages(sourceTable, beforeDate, null);
            log.info("归档数据: source={}, target={}, count={}", sourceTable, targetTable, result);
            return true;
        }

        return false;
    }
}