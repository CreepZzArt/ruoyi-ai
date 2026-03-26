package com.ruoyi.ai.domain.dto;

import java.math.BigDecimal;

/**
 * AI对话响应DTO
 */
public class AiResponse {

    /** 响应内容 */
    private String content;

    /** 提示token数 */
    private Integer promptTokens;

    /** 补全token数 */
    private Integer completionTokens;

    /** 总token数 */
    private Integer totalTokens;

    /** 费用（元） */
    private BigDecimal cost;

    /** 完成原因 */
    private String finishReason;

    /** 原始响应（用于调试） */
    private String rawResponse;

    /** 请求ID */
    private String requestId;

    /** 响应时间（毫秒） */
    private Long responseTime;

    // 构建器模式
    public static class Builder {
        private AiResponse response = new AiResponse();

        public Builder content(String content) {
            response.content = content;
            return this;
        }

        public Builder promptTokens(Integer promptTokens) {
            response.promptTokens = promptTokens;
            return this;
        }

        public Builder completionTokens(Integer completionTokens) {
            response.completionTokens = completionTokens;
            return this;
        }

        public Builder totalTokens(Integer totalTokens) {
            response.totalTokens = totalTokens;
            return this;
        }

        public Builder cost(BigDecimal cost) {
            response.cost = cost;
            return this;
        }

        public Builder finishReason(String finishReason) {
            response.finishReason = finishReason;
            return this;
        }

        public Builder rawResponse(String rawResponse) {
            response.rawResponse = rawResponse;
            return this;
        }

        public Builder requestId(String requestId) {
            response.requestId = requestId;
            return this;
        }

        public Builder responseTime(Long responseTime) {
            response.responseTime = responseTime;
            return this;
        }

        public AiResponse build() {
            return response;
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    // getter/setter
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public String getFinishReason() {
        return finishReason;
    }

    public void setFinishReason(String finishReason) {
        this.finishReason = finishReason;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Long getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Long responseTime) {
        this.responseTime = responseTime;
    }
}