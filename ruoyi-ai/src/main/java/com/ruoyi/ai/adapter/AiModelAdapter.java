package com.ruoyi.ai.adapter;

import com.ruoyi.ai.domain.dto.AiResponse;
import com.ruoyi.ai.domain.dto.AiChatRequest;  // 注意这个导入
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.function.BiConsumer;

/**
 * AI模型适配器接口
 */
public interface AiModelAdapter {

    /**
     * 获取厂商编码
     */
    String getFactoryCode();

    /**
     * 发送聊天请求
     */
    AiResponse sendChat(AiChatRequest request);  // 使用外部的 AiChatRequest

    /**
     * 发送聊天请求（流式模式）
     */
    void sendChatStream(AiChatRequest request, SseEmitter emitter, BiConsumer<String, Boolean> callback);
    /**
     * 估算token数量
     */
    int estimateTokens(String text);

    /**
     * 是否支持该模型
     */
    boolean supports(String modelCode);
}