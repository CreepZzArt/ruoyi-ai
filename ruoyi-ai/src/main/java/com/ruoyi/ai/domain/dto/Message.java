package com.ruoyi.ai.domain.dto;

/**
 * 对话消息（用于历史记录）
 */
public class Message {

    /** 角色（user/assistant/system） */
    private String role;

    /** 消息内容 */
    private String content;

    /** 消息时间 */
    private Long timestamp;

    public Message() {
    }

    public Message(String role, String content) {
        this.role = role;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}