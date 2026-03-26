package com.ruoyi.ai.domain.dto;

import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.domain.AiModel;
import com.ruoyi.ai.domain.AiApiConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

/**
 * AI对话请求DTO（增强版）
 */
public class AiChatRequest {

    /** 会话ID */
    @NotBlank(message = "会话ID不能为空")
    private String sessionId;

    /** 助手编码 */
    @NotBlank(message = "助手编码不能为空")
    private String assistantCode;

    /** 用户消息 */
    @NotBlank(message = "消息内容不能为空")
    @Size(max = 5000, message = "消息内容不能超过5000字符")
    private String message;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String userName;

    /** 客户端IP */
    private String ipaddr;

    /** 附加参数 */
    private Map<String, Object> extraParams;

    /** 是否流式输出 */
    private Boolean stream = false;

    /** 请求ID */
    private String requestId;

    // 以下是内部填充字段（不来自前端）
    private transient AiAssistant assistant;
    private transient AiModel model;
    private transient AiApiConfig apiConfig;
    private transient List<Message> history;

    // ========== getter/setter ==========

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getAssistantCode() {
        return assistantCode;
    }

    public void setAssistantCode(String assistantCode) {
        this.assistantCode = assistantCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public String getIpaddr() {
        return ipaddr;
    }

    public void setIpaddr(String ipaddr) {
        this.ipaddr = ipaddr;
    }

    public Map<String, Object> getExtraParams() {
        return extraParams;
    }

    public void setExtraParams(Map<String, Object> extraParams) {
        this.extraParams = extraParams;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    // ========== 内部填充字段的getter/setter ==========

    public AiAssistant getAssistant() {
        return assistant;
    }

    public void setAssistant(AiAssistant assistant) {
        this.assistant = assistant;
    }

    public AiModel getModel() {
        return model;
    }

    public void setModel(AiModel model) {
        this.model = model;
    }

    public AiApiConfig getApiConfig() {
        return apiConfig;
    }

    public void setApiConfig(AiApiConfig apiConfig) {
        this.apiConfig = apiConfig;
    }

    public List<Message> getHistory() {
        return history;
    }

    public void setHistory(List<Message> history) {
        this.history = history;
    }
}