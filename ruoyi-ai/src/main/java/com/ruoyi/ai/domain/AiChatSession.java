package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import java.util.Date;

/**
 * AI会话对象（用于会话列表展示）
 */
public class AiChatSession {

    /** 会话ID */
    @Excel(name = "会话ID")
    private String sessionId;

    /** 助手ID */
    private Long assistantId;

    /** 助手名称 */
    @Excel(name = "助手名称")
    private String assistantName;

    /** 用户ID */
    private Long userId;

    /** 用户名称 */
    @Excel(name = "用户名称")
    private String userName;

    /** 会话开始时间 */
    @Excel(name = "开始时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 最后消息时间 */
    @Excel(name = "最后时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date lastTime;

    /** 消息数量 */
    @Excel(name = "消息数量")
    private Integer messageCount;

    /** 最后一条消息预览 */
    @Excel(name = "最后消息")
    private String lastMessage;

    /** 最后一条消息的角色（user/assistant） */
    private String lastMessageRole;

    /** 总token数 */
    private Integer totalTokens;

    /** 总费用 */
    private Double totalCost;

    // 无参构造
    public AiChatSession() {
    }

    // 有参构造（用于Mapper查询）
    public AiChatSession(String sessionId, Long assistantId, String assistantName,
                         Long userId, String userName, Date startTime,
                         Date lastTime, Integer messageCount) {
        this.sessionId = sessionId;
        this.assistantId = assistantId;
        this.assistantName = assistantName;
        this.userId = userId;
        this.userName = userName;
        this.startTime = startTime;
        this.lastTime = lastTime;
        this.messageCount = messageCount;
    }

    // Getter和Setter方法
    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getAssistantId() {
        return assistantId;
    }

    public void setAssistantId(Long assistantId) {
        this.assistantId = assistantId;
    }

    public String getAssistantName() {
        return assistantName;
    }

    public void setAssistantName(String assistantName) {
        this.assistantName = assistantName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getLastTime() {
        return lastTime;
    }

    public void setLastTime(Date lastTime) {
        this.lastTime = lastTime;
    }

    public Integer getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getLastMessageRole() {
        return lastMessageRole;
    }

    public void setLastMessageRole(String lastMessageRole) {
        this.lastMessageRole = lastMessageRole;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(Integer totalTokens) {
        this.totalTokens = totalTokens;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return "AiChatSession{" +
                "sessionId='" + sessionId + '\'' +
                ", assistantName='" + assistantName + '\'' +
                ", userName='" + userName + '\'' +
                ", lastTime=" + lastTime +
                ", messageCount=" + messageCount +
                '}';
    }
}