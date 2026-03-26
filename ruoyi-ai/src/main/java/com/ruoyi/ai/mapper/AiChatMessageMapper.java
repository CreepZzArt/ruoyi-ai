package com.ruoyi.ai.mapper;

import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 对话消息Mapper接口
 */
public interface AiChatMessageMapper {

    // ========== 基础CRUD ==========

    /**
     * 插入消息（支持动态表名）
     */
    int insertMessage(AiChatMessage message);

    /**
     * 根据会话ID查询消息
     */
    List<AiChatMessage> selectMessagesBySessionId(@Param("sessionId") String sessionId,
                                                  @Param("tableName") String tableName,
                                                  @Param("limit") int limit);

    // ========== 扩展查询 ==========

    /**
     * 根据时间范围查询消息（跨表查询）
     */
    List<AiChatMessage> selectMessagesByTimeRange(@Param("tableNames") String[] tableNames,
                                                  @Param("startTime") Date startTime,
                                                  @Param("endTime") Date endTime,
                                                  @Param("assistantId") Long assistantId,
                                                  @Param("userId") Long userId);

    /**
     * 查询会话列表（去重）
     */
    List<AiChatSession> selectSessionList(@Param("tableName") String tableName,
                                          @Param("userId") Long userId,
                                          @Param("assistantId") Long assistantId);

    /**
     * 统计Token使用量（按日期）
     */
    List<Map<String, Object>> sumTokensByDate(@Param("tableName") String tableName,
                                              @Param("startTime") Date startTime,
                                              @Param("endTime") Date endTime,
                                              @Param("assistantId") Long assistantId);

    /**
     * 统计API调用情况
     */
    List<Map<String, Object>> sumApiCalls(@Param("tableName") String tableName,
                                          @Param("startTime") Date startTime,
                                          @Param("endTime") Date endTime);

    /**
     * 删除过期数据
     */
    int deleteExpiredMessages(@Param("tableName") String tableName,
                              @Param("expireTime") Date expireTime,
                              @Param("limit") Integer limit);

    /**
     * 批量插入消息
     */
    int batchInsertMessages(@Param("list") List<AiChatMessage> list,
                            @Param("targetTable") String targetTable);

    // ========== 分表管理 ==========

    /**
     * 检查表是否存在
     */
    int checkTableExists(@Param("tableName") String tableName);

    /**
     * 创建新表（基于模板）
     */
    int createTable(@Param("newTableName") String newTableName);

    /**
     * 获取所有分表列表
     */
    List<String> listTables();

    /**
     * 删除表（谨慎使用）
     */
    int dropTable(@Param("tableName") String tableName);

    /**
     * 获取会话详情
     */
    AiChatSession getSessionDetail(@Param("tableName") String tableName,
                                   @Param("sessionId") String sessionId);

    /**
     * 删除会话消息
     */
    int deleteBySessionId(@Param("tableName") String tableName,
                          @Param("sessionId") String sessionId);
}