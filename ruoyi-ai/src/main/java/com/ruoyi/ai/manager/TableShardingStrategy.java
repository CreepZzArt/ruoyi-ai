package com.ruoyi.ai.manager;

import com.ruoyi.ai.domain.AiChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 分表策略管理器
 */
@Component
public class TableShardingStrategy {

    private static final Logger log = LoggerFactory.getLogger(TableShardingStrategy.class);
    private static final String BASE_TABLE_NAME = "ai_chat_message";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 缓存已存在的表
    private final Set<String> existingTables = ConcurrentHashMap.newKeySet();

    /**
     * 根据时间获取表名
     */
    public String getTableName(Date date) {
        if (date == null) {
            date = new Date();
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH) + 1;
        return String.format("%s_%d_%02d", BASE_TABLE_NAME, year, month);
    }

    /**
     * 获取当前月份的表名
     */
    public String getCurrentMonthTable() {
        return getTableName(new Date());
    }

    /**
     * 设置消息的表名并确保表存在
     */
    public void setTableNameAndEnsure(AiChatMessage message) {
        if (message.getMessageTime() == null) {
            message.setMessageTime(new Date());
        }
        String tableName = getTableName(message.getMessageTime());
        message.setTableName(tableName);

        // 确保表存在
        ensureTableExists(tableName);
    }

    /**
     * 确保表存在，不存在则创建
     */
    private void ensureTableExists(String tableName) {
        // 如果缓存中有，直接返回
        if (existingTables.contains(tableName)) {
            return;
        }

        // 双重检查锁
        synchronized (this) {
            if (existingTables.contains(tableName)) {
                return;
            }

            if (!checkTableExists(tableName)) {
                createTable(tableName);
                log.info("动态创建表: {}", tableName);
            }

            existingTables.add(tableName);
        }
    }

    /**
     * 检查表是否存在
     */
    private boolean checkTableExists(String tableName) {
        String sql = "SELECT COUNT(*) FROM information_schema.tables " +
                "WHERE table_schema = database() AND table_name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
        return count != null && count > 0;
    }

    /**
     * 创建表（基于模板表）
     */
    private void createTable(String tableName) {
        String createSql = "CREATE TABLE `" + tableName + "` LIKE `ai_chat_message_template`";
        jdbcTemplate.execute(createSql);
    }

    /**
     * 获取时间范围内的所有表名
     */
    public String[] getTableNames(Date startTime, Date endTime) {
        Calendar start = Calendar.getInstance();
        start.setTime(startTime);

        Calendar end = Calendar.getInstance();
        end.setTime(endTime);

        java.util.ArrayList<String> tables = new java.util.ArrayList<>();

        while (!start.after(end)) {
            int year = start.get(Calendar.YEAR);
            int month = start.get(Calendar.MONTH) + 1;
            tables.add(String.format("%s_%d_%02d", BASE_TABLE_NAME, year, month));
            start.add(Calendar.MONTH, 1);
        }

        return tables.toArray(new String[0]);
    }
}