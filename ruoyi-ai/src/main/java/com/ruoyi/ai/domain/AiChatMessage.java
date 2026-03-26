package com.ruoyi.ai.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 对话消息对象 ai_chat_message
 */
public class AiChatMessage extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 消息ID */
    @Excel(name = "消息编号")
    private Long id;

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

    /** 用户登录名 */
    @Excel(name = "用户名")
    private String userName;

    /** 模型ID */
    private Long modelId;

    /** 模型名称 */
    @Excel(name = "模型名称")
    private String modelName;

    /** 使用的API配置 */
    private Long apiConfigId;

    /** 用户提问 */
    @Excel(name = "用户提问")
    private String question;

    /** AI回答 */
    @Excel(name = "AI回答")
    private String answer;

    /** 提示token数 */
    @Excel(name = "提示token")
    private Integer promptTokens;

    /** 补全token数 */
    @Excel(name = "补全token")
    private Integer completionTokens;

    /** 总token数 */
    @Excel(name = "总token")
    private Integer totalTokens;

    /** 实际费用 */
    @Excel(name = "费用")
    private BigDecimal cost;

    /** 消息时间 */
    @Excel(name = "消息时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date messageTime;

    /** IP地址 */
    @Excel(name = "IP地址")
    private String ipaddr;

    /** 状态（0成功 1失败） */
    @Excel(name = "状态", readConverterExp = "0=成功,1=失败")
    private String status;

    /** 错误信息 */
    private String errorMsg;

    /** 分表名（非数据库字段） */
    private transient String tableName;

    // ========== getter/setter ==========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Long getApiConfigId() {
        return apiConfigId;
    }

    public void setApiConfigId(Long apiConfigId) {
        this.apiConfigId = apiConfigId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(Integer promptTokens) {
        this.promptTokens = promptTokens;
    }

    public Integer getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(Integer completionTokens) {
        this.completionTokens = completionTokens;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(Integer totalTokens) {
        this.totalTokens = totalTokens;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public Date getMessageTime() {
        return messageTime;
    }

    public void setMessageTime(Date messageTime) {
        this.messageTime = messageTime;
    }

    public String getIpaddr() {
        return ipaddr;
    }

    public void setIpaddr(String ipaddr) {
        this.ipaddr = ipaddr;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    @Override
    public String toString() {
        return "AiChatMessage{" +
                "id=" + id +
                ", sessionId='" + sessionId + '\'' +
                ", messageTime=" + messageTime +
                ", status='" + status + '\'' +
                '}';
    }
}