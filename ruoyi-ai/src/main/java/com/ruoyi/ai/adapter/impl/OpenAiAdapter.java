package com.ruoyi.ai.adapter.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.ai.adapter.AiModelAdapter;
import com.ruoyi.ai.domain.AiApiConfig;
import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.domain.AiModel;
import com.ruoyi.ai.domain.dto.AiChatRequest;
import com.ruoyi.ai.domain.dto.AiResponse;
import com.ruoyi.ai.domain.dto.Message;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * OpenAI适配器（兼容DeepSeek、Azure等厂商）
 */
@Component("openai")
public class OpenAiAdapter implements AiModelAdapter {

    private static final Logger log = LoggerFactory.getLogger(OpenAiAdapter.class);
    private static final String DEFAULT_API_URL = "https://api.openai.com";

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public String getFactoryCode() {
        return "openai";
    }

    /**
     * 流式发送聊天
     */
    public void sendChatStream(AiChatRequest request, SseEmitter emitter, BiConsumer<String, Boolean> callback) {
        long startTime = System.currentTimeMillis();
        String requestId = java.util.UUID.randomUUID().toString();

        // 在单独的线程中执行流式请求，避免阻塞主线程
        new Thread(() -> {
            try {
                AiAssistant assistant = request.getAssistant();
                AiApiConfig apiConfig = request.getApiConfig();
                AiModel model = request.getModel();

                if (assistant == null || apiConfig == null || model == null) {
                    throw new ServiceException("请求参数不完整");
                }

                String baseUrl = StringUtils.isNotEmpty(apiConfig.getBaseUrl())
                        ? apiConfig.getBaseUrl() : DEFAULT_API_URL;

                // 构建消息列表
                List<OpenAiMessage> messages = new ArrayList<>();

                if (StringUtils.isNotEmpty(assistant.getPromptTemplate())) {
                    messages.add(new OpenAiMessage("system", assistant.getPromptTemplate()));
                }

                if (request.getHistory() != null) {
                    for (Message history : request.getHistory()) {
                        if (history != null && StringUtils.isNotEmpty(history.getContent())) {
                            messages.add(new OpenAiMessage(history.getRole(), history.getContent()));
                        }
                    }
                }

                messages.add(new OpenAiMessage("user", request.getMessage()));

                // 构建请求体，开启流式
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", model.getModelCode());
                requestBody.put("messages", messages);
                requestBody.put("temperature", assistant.getTemperature());
                requestBody.put("max_tokens", assistant.getMaxTokens());
                requestBody.put("stream", true);  // 开启流式

                // 设置请求头
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.setBearerAuth(apiConfig.getDecryptedKey());

                // 发送流式请求
                HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);
                String url = baseUrl + "/v1/chat/completions";

                // 使用RestTemplate的execute方法处理流式响应
                restTemplate.execute(url, HttpMethod.POST, requestCallback(entity), responseExtractor(emitter, callback, requestId));

            } catch (Exception e) {
                log.error("DeepSeek流式调用失败, requestId: {}", requestId, e);
                callback.accept(null, true);
            }
        }).start();
    }

    /**
     * 请求回调
     */
    private RequestCallback requestCallback(HttpEntity<String> entity) {
        return clientHttpRequest -> {
            clientHttpRequest.getHeaders().putAll(entity.getHeaders());
            clientHttpRequest.getBody().write(entity.getBody().getBytes());
        };
    }

    /**
     * 响应提取器（处理流式数据）
     */
    private ResponseExtractor<Void> responseExtractor(SseEmitter emitter, BiConsumer<String, Boolean> callback, String requestId) {
        return clientHttpResponse -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientHttpResponse.getBody(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // SSE数据格式: data: {"id":"xxx","choices":[{"delta":{"content":"xxx"}}]}
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        if ("[DONE]".equals(data)) {
                            log.info("流式响应结束, requestId: {}", requestId);
                            callback.accept(null, true);  // 发送结束信号
                            break;
                        }

                        try {
                            JSONObject json = JSON.parseObject(data);
                            JSONArray choices = json.getJSONArray("choices");
                            if (choices != null && !choices.isEmpty()) {
                                JSONObject choice = choices.getJSONObject(0);
                                JSONObject delta = choice.getJSONObject("delta");
                                String content = delta.getString("content");
                                if (StringUtils.isNotEmpty(content)) {
                                    // 发送每个字符块
                                    callback.accept(content, false);
                                }
                            }
                        } catch (Exception e) {
                            log.warn("解析SSE数据失败: {}", data, e);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("处理流式响应失败", e);
                callback.accept(null, true);
            }
            return null;
        };
    }

    /**
     * 截断字符串（替代StringUtils.abbr）
     */
    private String abbr(String text, int length) {
        if (text == null) {
            return "";
        }
        if (text.length() <= length) {
            return text;
        }
        return text.substring(0, length) + "...";
    }


    @Override
    public AiResponse sendChat(AiChatRequest request) {
        long startTime = System.currentTimeMillis();
        String requestId = java.util.UUID.randomUUID().toString();

        try {
            // 获取配置
            AiAssistant assistant = request.getAssistant();
            AiApiConfig apiConfig = request.getApiConfig();
            AiModel model = request.getModel();

            if (assistant == null || apiConfig == null || model == null) {
                throw new ServiceException("请求参数不完整");
            }

            // ========== 添加调试日志 ==========
            log.info("=== API密钥调试信息 ===");
            log.info("API配置ID: {}", apiConfig.getId());
            log.info("API配置名称: {}", apiConfig.getConfigName());
            log.info("API地址: {}", apiConfig.getBaseUrl());
            log.info("API密钥长度: {}", apiConfig.getDecryptedKey() != null ? apiConfig.getDecryptedKey().length() : 0);
            log.info("API密钥前缀: {}", apiConfig.getDecryptedKey() != null && apiConfig.getDecryptedKey().length() > 10
                    ? apiConfig.getDecryptedKey().substring(0, 10) + "..." : "null");
            log.info("=========================");

            String baseUrl = StringUtils.isNotEmpty(apiConfig.getBaseUrl())
                    ? apiConfig.getBaseUrl() : DEFAULT_API_URL;

            // 构建消息列表
            List<OpenAiMessage> messages = new ArrayList<>();

            // 添加系统提示
            if (StringUtils.isNotEmpty(assistant.getPromptTemplate())) {
                messages.add(new OpenAiMessage("system", assistant.getPromptTemplate()));
                log.debug("添加系统提示: {}", assistant.getPromptTemplate());
            }

            // 添加历史消息（过滤空内容）
            if (request.getHistory() != null && !request.getHistory().isEmpty()) {
                int historyCount = 0;
                for (Message history : request.getHistory()) {
                    if (history != null && StringUtils.isNotEmpty(history.getContent())) {
                        messages.add(new OpenAiMessage(history.getRole(), history.getContent()));
                        historyCount++;
                    } else {
                        log.debug("跳过空内容的历史消息");
                    }
                }
                log.debug("添加历史消息: {} 条", historyCount);
            }

            // 添加当前消息
            if (StringUtils.isEmpty(request.getMessage())) {
                throw new ServiceException("消息内容不能为空");
            }
            messages.add(new OpenAiMessage("user", request.getMessage()));
            log.debug("添加当前消息: {}", abbr(request.getMessage(), 50));

            // 调试日志：打印完整的消息列表
            if (log.isDebugEnabled()) {
                StringBuilder sb = new StringBuilder("\n发送给API的消息列表:\n");
                for (OpenAiMessage msg : messages) {
                    sb.append("  ").append(msg.getRole()).append(": ")
                            .append(abbr(msg.getContent(), 100)).append("\n");
                }
                log.debug(sb.toString());
            }

            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model.getModelCode());
            requestBody.put("messages", messages);
            requestBody.put("temperature", assistant.getTemperature());
            requestBody.put("max_tokens", assistant.getMaxTokens());
            requestBody.put("stream", false);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiConfig.getDecryptedKey());

            // 发送请求
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);
            String url = baseUrl + "/v1/chat/completions";

            log.info("发送请求到: {}, model: {}, requestId: {}", url, model.getModelCode(), requestId);

            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            // 解析响应
            JSONObject responseBody = JSON.parseObject(responseEntity.getBody());
            JSONObject choice = responseBody.getJSONArray("choices").getJSONObject(0);
            JSONObject message = choice.getJSONObject("message");
            JSONObject usage = responseBody.getJSONObject("usage");

            long costTime = System.currentTimeMillis() - startTime;
            log.info("API调用成功, requestId: {}, 耗时: {}ms, tokens: {}",
                    requestId, costTime, usage.getInteger("total_tokens"));

            // 构建响应
            return AiResponse.builder()
                    .content(message.getString("content"))
                    .promptTokens(usage.getInteger("prompt_tokens"))
                    .completionTokens(usage.getInteger("completion_tokens"))
                    .totalTokens(usage.getInteger("total_tokens"))
                    .finishReason(choice.getString("finish_reason"))
                    .rawResponse(responseEntity.getBody())
                    .requestId(requestId)
                    .responseTime(costTime)
                    .build();

        } catch (HttpClientErrorException e) {
            log.error("API HTTP调用失败, requestId: {}, status: {}, response: {}",
                    requestId, e.getStatusCode(), e.getResponseBodyAsString(), e);

            // 尝试解析错误信息
            String errorMsg = e.getMessage();
            try {
                JSONObject errorBody = JSON.parseObject(e.getResponseBodyAsString());
                if (errorBody != null && errorBody.getJSONObject("error") != null) {
                    errorMsg = errorBody.getJSONObject("error").getString("message");
                }
            } catch (Exception ex) {
                // 忽略解析错误
            }

            throw new ServiceException("API调用失败: " + errorMsg);

        } catch (ResourceAccessException e) {
            log.error("API网络连接失败, requestId: {}", requestId, e);
            throw new ServiceException("API网络连接失败，请检查网络");

        } catch (Exception e) {
            log.error("API调用失败, requestId: {}", requestId, e);
            throw new ServiceException("API调用失败: " + e.getMessage());
        }
    }

    @Override
    public int estimateTokens(String text) {
        if (text == null) return 0;

        // 简单估算：英文约0.3 token/字符，中文约1.5 token/字
        int chineseCount = 0;
        int englishCount = 0;

        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FA5) {
                chineseCount++;
            } else {
                englishCount++;
            }
        }

        // 基础token数 + 5作为安全裕量
        return (int)(chineseCount * 1.5 + englishCount * 0.3) + 5;
    }

    @Override
    public boolean supports(String modelCode) {
        if (modelCode == null) return false;

        // 支持 OpenAI、DeepSeek 和其他兼容模型的模型
        String lowerModel = modelCode.toLowerCase();
        return lowerModel.startsWith("gpt-") ||
                lowerModel.startsWith("text-") ||
                lowerModel.contains("deepseek") ||
                lowerModel.contains("claude") ||
                lowerModel.contains("glm") ||
                lowerModel.contains("qwen");
    }

    /**
     * OpenAI消息内部类
     */
    static class OpenAiMessage {
        private String role;
        private String content;

        public OpenAiMessage(String role, String content) {
            this.role = role;
            this.content = content;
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
    }
}