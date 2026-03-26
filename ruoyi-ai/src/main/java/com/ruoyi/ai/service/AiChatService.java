package com.ruoyi.ai.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.ruoyi.ai.adapter.AiModelAdapter;
import com.ruoyi.ai.domain.AiApiConfig;
import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiModel;
import com.ruoyi.ai.domain.dto.AiChatRequest;
import com.ruoyi.ai.domain.dto.AiResponse;
import com.ruoyi.ai.domain.dto.Message;
import com.ruoyi.ai.manager.ApiConfigManager;
import com.ruoyi.ai.manager.TableShardingStrategy;
import com.ruoyi.ai.mapper.AiAssistantMapper;
import com.ruoyi.ai.mapper.AiChatMessageMapper;
import com.ruoyi.ai.monitor.AiMonitor;
import com.ruoyi.ai.utils.CostCalculator;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.function.BiConsumer;

/**
 * AI核心对话服务
 */
@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    @Autowired
    private Map<String, AiModelAdapter> adapterMap;

    @Autowired
    private ApiConfigManager apiConfigManager;

    @Autowired
    private CostCalculator costCalculator;

    @Autowired
    private TableShardingStrategy shardingStrategy;

    @Autowired
    private AiAssistantMapper assistantMapper;

    @Autowired
    private AiChatMessageMapper chatMessageMapper;

    @Autowired
    @Qualifier("logExecutor")
    private ThreadPoolTaskExecutor logExecutor;

    @Autowired
    private AiMonitor aiMonitor;

    // 本地缓存（Caffeine）
    private Cache<String, AiAssistant> localCache;

    /**
     * 清除助手配置缓存
     */
    public void clearAssistantCache(String assistantCode) {
        String cacheKey = "ai:assistant:" + assistantCode;
        localCache.invalidate(cacheKey);
        log.info("Caffeine缓存已清除: {}", cacheKey);
    }

    @PostConstruct
    public void init() {
        // 初始化本地缓存：最大1000条，过期5分钟
        localCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats()
                .build();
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

    /**
     * 核心对话方法
     */
    public AiResponse sendChat(AiChatRequest request) {
        long startTime = System.currentTimeMillis();
        String requestId = IdUtils.fastUUID();

        log.info("AI对话请求开始, requestId: {}, sessionId: {}, message: {}",
                requestId, request.getSessionId(), abbr(request.getMessage(), 50));

        try {
            // 1. 获取助手配置（多级缓存）
            AiAssistant assistant = getAssistantConfig(request.getAssistantCode());
            if (assistant == null) {
                throw new ServiceException("助手配置不存在");
            }

            // 2. 校验助手开关
            if (!"0".equals(assistant.getEnabled())) {
                throw new ServiceException("助手[" + assistant.getAssistantName() + "]已关闭");
            }

            // 3. 获取模型信息
            AiModel model = assistant.getModel();
            if (model == null) {
                throw new ServiceException("助手未配置模型");
            }

            // 4. 获取API配置（带限流和轮询）
            AiApiConfig apiConfig = apiConfigManager.getAvailableConfig(
                    assistant.getApiConfigId(), model.getFactoryId());

            log.info("厂商信息: factoryId={}, factoryCode={}",
                    apiConfig.getFactory().getId(),
                    apiConfig.getFactory().getFactoryCode());

            // 5. 限流检查
            checkRateLimit(apiConfig);

            // 6. 构建上下文 - 根据promptTemplate决定是否使用历史消息
            List<Message> history = new ArrayList<>();

            // 判断promptTemplate是否有值
            boolean hasPrompt = StringUtils.isNotEmpty(assistant.getPromptTemplate());

            if (hasPrompt) {
                // 情况2: prompt有值 - 严格遵守prompt，不加载历史上下文
                log.debug("助手有系统人设，严格遵守prompt，不加载历史上下文: {}", assistant.getAssistantName());
                // history 保持为空列表，不加载任何历史消息
            } else {
                // 情况1: prompt为空 - 纯上下文对话
                log.debug("助手无系统人设，仅使用历史上下文: {}", assistant.getAssistantName());

                int maxContextTokens = model.getMaxContext() != null ? model.getMaxContext() : 4096;
                int messageTokens = estimateTokens(request.getMessage());
                int availableTokens = maxContextTokens - messageTokens - 500;

                history = buildContextWithTokenLimit(request.getSessionId(), availableTokens);
                log.debug("加载纯对话上下文: {} 条消息", history.size() / 2);
            }

            // 7. 填充请求对象
            request.setAssistant(assistant);
            request.setModel(model);
            request.setApiConfig(apiConfig);
            request.setHistory(history);

            // 8. 选择合适的适配器
            AiModelAdapter adapter = getAdapter(apiConfig.getFactory().getFactoryCode());

            // 9. 调用AI模型
            AiResponse response = adapter.sendChat(request);

            // 10. 计算费用
            BigDecimal cost = costCalculator.calculate(
                    model,
                    response.getPromptTokens() != null ? response.getPromptTokens() : 0,
                    response.getCompletionTokens() != null ? response.getCompletionTokens() : 0
            );
            response.setCost(cost);

            // 11. 异步记录日志
            saveChatLogAsync(request, assistant, apiConfig, response, requestId);

            // 12. 记录监控
            long costTime = System.currentTimeMillis() - startTime;
            aiMonitor.recordSuccess(
                    apiConfig.getFactory().getFactoryCode(),
                    model.getModelName(),
                    apiConfig.getId(),
                    response,
                    costTime
            );

            log.info("AI对话成功, requestId: {}, 耗时: {}ms, tokens: {}, cost: {}",
                    requestId, costTime, response.getTotalTokens(), cost);

            return response;

        } catch (Exception e) {
            log.error("AI对话失败, requestId: {}, error: {}", requestId, e.getMessage(), e);

            // 记录失败监控
            aiMonitor.recordFailure(null, null);

            // 记录失败日志
            saveErrorLogAsync(request, e.getMessage(), requestId);

            throw new ServiceException("AI服务异常: " + e.getMessage());
        }
    }
    /**
     * 多级缓存获取助手配置
     */
    public AiAssistant getAssistantConfig(String code) {
        String cacheKey = "ai:assistant:" + code;

        // 1. 一级缓存：Caffeine
        AiAssistant assistant = localCache.getIfPresent(cacheKey);
        if (assistant != null) {
            log.debug("从Caffeine缓存获取助手配置: {}", code);
            return assistant;
        }

        // 2. 二级缓存：Redis (key 现在是 Object 类型)
        assistant = (AiAssistant) redisTemplate.opsForValue().get(cacheKey);
        if (assistant != null) {
            localCache.put(cacheKey, assistant);
            log.debug("从Redis缓存获取助手配置: {}", code);
            return assistant;
        }

        // 3. 三级缓存：数据库
        assistant = assistantMapper.selectAiAssistantByCode(code);
        if (assistant != null) {
            // 写入Redis（5分钟过期）
            redisTemplate.opsForValue().set(cacheKey, assistant, 5, TimeUnit.MINUTES);
            localCache.put(cacheKey, assistant);
            log.debug("从数据库加载助手配置: {}", code);
        }

        return assistant;
    }

    /**
     * Redis分布式限流
     */
    private void checkRateLimit(AiApiConfig apiConfig) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
        String minuteKey = sdf.format(new Date());
        String rateKey = "ai:rate:api:" + apiConfig.getId() + ":" + minuteKey;

        // 将 String key 转为 Object
        Long count = redisTemplate.opsForValue().increment(rateKey);

        if (count != null && count == 1) {
            redisTemplate.expire(rateKey, 70, TimeUnit.SECONDS);
        }

        if (count != null && count > apiConfig.getRateLimit()) {
            log.warn("API调用超限, apiConfigId: {}, 当前: {}, 限制: {}",
                    apiConfig.getId(), count, apiConfig.getRateLimit());
            throw new ServiceException("该API调用过于频繁，请稍后重试");
        }
    }


    /**
     * 基于Token截断的上下文构建
     */
    private List<Message> buildContextWithTokenLimit(String sessionId, int maxTokens) {
        if (maxTokens <= 0) {
            return Collections.emptyList();
        }

        // 获取最近20条消息
        List<AiChatMessage> history = getRecentMessages(sessionId, 20);
        if (history.isEmpty()) {
            return Collections.emptyList();
        }

        List<Message> result = new ArrayList<>();
        int totalTokens = 0;
        int validMessagesCount = 0;

        // 从最早的消息开始取（保持对话顺序）
        for (AiChatMessage msg : history) {
            // 只处理成功的消息
            if (!"0".equals(msg.getStatus())) {
                log.debug("跳过非成功消息, id: {}, status: {}", msg.getId(), msg.getStatus());
                continue;
            }

            // 检查是否有用户消息
            boolean hasUserMessage = StringUtils.isNotEmpty(msg.getQuestion());
            // 检查是否有助手回复
            boolean hasAssistantMessage = StringUtils.isNotEmpty(msg.getAnswer());

            // 如果这条记录没有任何有效内容，跳过
            if (!hasUserMessage && !hasAssistantMessage) {
                log.debug("跳过空消息, id: {}", msg.getId());
                continue;
            }

            // 先添加用户消息（如果有）
            if (hasUserMessage) {
                int userTokens = estimateTokens(msg.getQuestion());
                if (totalTokens + userTokens <= maxTokens) {
                    result.add(new Message("user", msg.getQuestion()));
                    totalTokens += userTokens;
                    validMessagesCount++;
                } else {
                    break;
                }
            }

            // 再添加助手回复（如果有）
            if (hasAssistantMessage) {
                int assistantTokens = estimateTokens(msg.getAnswer());
                if (totalTokens + assistantTokens <= maxTokens) {
                    result.add(new Message("assistant", msg.getAnswer()));
                    totalTokens += assistantTokens;
                    validMessagesCount++;
                } else {
                    break;
                }
            }
        }

        log.debug("构建上下文完成, sessionId: {}, 原始{}条, 有效{}条, 最终{}条, tokens:{}",
                sessionId, history.size(), validMessagesCount, result.size(), totalTokens);

        return result;
    }

    /**
     * 获取最近的消息
     */
    private List<AiChatMessage> getRecentMessages(String sessionId, int limit) {
        try {
            // 使用当前月份的表查询
            String tableName = shardingStrategy.getCurrentMonthTable();
            return chatMessageMapper.selectMessagesBySessionId(sessionId, tableName, limit);
        } catch (Exception e) {
            log.error("获取历史消息失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 估算token数量
     */
    private int estimateTokens(String text) {
        if (StringUtils.isEmpty(text)) return 0;

        // 简单估算：中文约1.5 token/字，英文约0.3 token/字符
        int chineseCount = 0;
        int englishCount = 0;

        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FA5) {
                chineseCount++;
            } else {
                englishCount++;
            }
        }

        return (int)(chineseCount * 1.5 + englishCount * 0.3) + 5; // +5作为安全裕量
    }

    /**
     * 获取适配器
     */
    private AiModelAdapter getAdapter(String factoryCode) {
        log.info("获取适配器, factoryCode: {}", factoryCode);

        // 如果厂商是 deepseek，使用 openai 适配器（因为接口兼容）
        String targetFactoryCode = factoryCode;
        if ("deepseek".equals(factoryCode)) {
            targetFactoryCode = "openai";
            log.info("DeepSeek 厂商使用 OpenAI 适配器");
        }

        AiModelAdapter adapter = adapterMap.get(targetFactoryCode);
        if (adapter == null) {
            // 尝试按前缀匹配
            for (Map.Entry<String, AiModelAdapter> entry : adapterMap.entrySet()) {
                if (factoryCode.startsWith(entry.getKey())) {
                    log.info("通过前缀匹配到适配器: {} -> {}", factoryCode, entry.getKey());
                    return entry.getValue();
                }
            }
            log.error("不支持的厂商: {}, 可用适配器: {}", factoryCode, adapterMap.keySet());
            throw new ServiceException("不支持的厂商: " + factoryCode);
        }

        log.info("找到适配器: {}", adapter.getClass().getSimpleName());
        return adapter;
    }

    /**
     * 异步保存对话日志
     */
    private void saveChatLogAsync(AiChatRequest request, AiAssistant assistant,
                                  AiApiConfig apiConfig, AiResponse response, String requestId) {
        logExecutor.execute(() -> {
            try {
                AiChatMessage message = new AiChatMessage();
                message.setSessionId(request.getSessionId());
                message.setAssistantId(assistant.getId());
                message.setAssistantName(assistant.getAssistantName());
                message.setUserId(request.getUserId());
                message.setUserName(request.getUserName());
                message.setModelId(assistant.getModelId());
                message.setModelName(assistant.getModel() != null ? assistant.getModel().getModelName() : null);
                message.setApiConfigId(apiConfig.getId());
                message.setQuestion(request.getMessage());
                message.setAnswer(response.getContent());
                message.setPromptTokens(response.getPromptTokens());
                message.setCompletionTokens(response.getCompletionTokens());
                message.setTotalTokens(response.getTotalTokens());
                message.setCost(response.getCost());
                message.setMessageTime(new Date());
                message.setIpaddr(request.getIpaddr());
                message.setStatus("0");
                message.setCreateTime(new Date());

                // 设置分表名并确保表存在
                shardingStrategy.setTableNameAndEnsure(message);

                // 插入数据库
                chatMessageMapper.insertMessage(message);

                log.debug("对话日志保存成功, requestId: {}, table: {}", requestId, message.getTableName());
            } catch (Exception e) {
                log.error("保存对话日志失败, requestId: {}", requestId, e);
            }
        });
    }

    /**
     * 异步保存错误日志
     */
    private void saveErrorLogAsync(AiChatRequest request, String errorMsg, String requestId) {
        logExecutor.execute(() -> {
            try {
                AiChatMessage message = new AiChatMessage();
                message.setSessionId(request != null ? request.getSessionId() : "unknown");
                // 设置一个默认值，比如0，表示未知助手
                message.setAssistantId(0L);  // 改为0而不是null
                message.setAssistantName("未知助手");
                message.setUserId(request != null ? request.getUserId() : null);
                message.setUserName(request != null ? request.getUserName() : null);
                message.setQuestion(request != null ? request.getMessage() : null);
                message.setStatus("1");
                message.setErrorMsg(StringUtils.substring(errorMsg, 0, 2000));
                message.setMessageTime(new Date());
                message.setCreateTime(new Date());

                // 设置分表名
                shardingStrategy.setTableNameAndEnsure(message);

                // 插入数据库
                chatMessageMapper.insertMessage(message);

                log.debug("错误日志保存成功, requestId: {}", requestId);
            } catch (Exception e) {
                log.error("保存错误日志失败, requestId: {}", requestId, e);
            }
        });
    }

    /**
     * 流式对话
     */
    public void sendChatStream(AiChatRequest request, SseEmitter emitter) {
        long startTime = System.currentTimeMillis();
        String requestId = IdUtils.fastUUID();

        log.info("AI流式对话请求开始, requestId: {}, sessionId: {}, message: {}",
                requestId, request.getSessionId(), abbr(request.getMessage(), 50));

        try {
            // 1. 获取助手配置（多级缓存）
            AiAssistant assistant = getAssistantConfig(request.getAssistantCode());
            if (assistant == null) {
                sendError(emitter, "助手配置不存在");
                return;
            }

            // 2. 校验助手开关
            if (!"0".equals(assistant.getEnabled())) {
                sendError(emitter, "助手[" + assistant.getAssistantName() + "]已关闭");
                return;
            }

            // 3. 获取模型信息
            AiModel model = assistant.getModel();
            if (model == null) {
                sendError(emitter, "助手未配置模型");
                return;
            }

            // 4. 获取API配置
            AiApiConfig apiConfig = apiConfigManager.getAvailableConfig(
                    assistant.getApiConfigId(), model.getFactoryId());

            log.info("厂商信息: factoryId={}, factoryCode={}",
                    apiConfig.getFactory().getId(),
                    apiConfig.getFactory().getFactoryCode());

            // 5. 限流检查
            checkRateLimit(apiConfig);

            // 6. 构建上下文
            List<Message> history = new ArrayList<>();
            boolean hasPrompt = StringUtils.isNotEmpty(assistant.getPromptTemplate());

            if (!hasPrompt) {
                int maxContextTokens = model.getMaxContext() != null ? model.getMaxContext() : 4096;
                int messageTokens = estimateTokens(request.getMessage());
                int availableTokens = maxContextTokens - messageTokens - 500;
                history = buildContextWithTokenLimit(request.getSessionId(), availableTokens);
            }

            // 7. 填充请求对象
            request.setAssistant(assistant);
            request.setModel(model);
            request.setApiConfig(apiConfig);
            request.setHistory(history);

            // 8. 获取适配器
            AiModelAdapter adapter = getAdapter(apiConfig.getFactory().getFactoryCode());

            // 9. 发送开始事件
            sendEvent(emitter, "start", Map.of(
                    "requestId", requestId,
                    "sessionId", request.getSessionId(),
                    "model", model.getModelName()
            ));

            // 10. 收集完整的回答用于保存日志
            StringBuilder fullAnswer = new StringBuilder();

            // 11. 流式调用AI（需要适配器支持流式输出）
            adapter.sendChatStream(request, emitter, (chunk, isEnd) -> {
                if (StringUtils.isNotEmpty(chunk)) {
                    fullAnswer.append(chunk);
                    sendChunk(emitter, chunk);
                }
                if (isEnd) {
                    // 计算费用（需要适配器返回token信息）
                    long costTime = System.currentTimeMillis() - startTime;
                    AiResponse response = AiResponse.builder()
                            .content(fullAnswer.toString())
                            .promptTokens(estimateTokens(request.getMessage()))
                            .completionTokens(estimateTokens(fullAnswer.toString()))
                            .totalTokens(estimateTokens(request.getMessage()) + estimateTokens(fullAnswer.toString()))
                            .cost(BigDecimal.ZERO)
                            .requestId(requestId)
                            .responseTime(costTime)
                            .build();

                    // 计算实际费用
                    BigDecimal cost = costCalculator.calculate(
                            model,
                            response.getPromptTokens(),
                            response.getCompletionTokens()
                    );
                    response.setCost(cost);

                    // 异步保存日志
                    saveChatLogAsync(request, assistant, apiConfig, response, requestId);

                    // 记录监控
                    aiMonitor.recordSuccess(
                            apiConfig.getFactory().getFactoryCode(),
                            model.getModelName(),
                            apiConfig.getId(),
                            response,
                            costTime
                    );

                    sendDone(emitter);
                    log.info("AI流式对话成功, requestId: {}, 耗时: {}ms, tokens: {}, cost: {}",
                            requestId, costTime, response.getTotalTokens(), cost);
                }
            });

        } catch (Exception e) {
            log.error("AI流式对话失败, requestId: {}, error: {}", requestId, e.getMessage(), e);
            sendError(emitter, e.getMessage());
            saveErrorLogAsync(request, e.getMessage(), requestId);
        }
    }

    /**
     * 发送SSE事件
     */
    private void sendEvent(SseEmitter emitter, String event, Object data) {
        try {
            emitter.send(SseEmitter.event()
                    .name(event)
                    .data(data));
        } catch (IOException e) {
            log.error("发送SSE事件失败", e);
            emitter.completeWithError(e);
        }
    }

    /**
     * 发送SSE数据块
     */
    public void sendChunk(SseEmitter emitter, String chunk) {
        try {
            emitter.send(SseEmitter.event()
                    .name("message")
                    .data(Map.of("content", chunk)));
        } catch (IOException e) {
            log.error("发送SSE数据块失败", e);
        }
    }

    /**
     * 发送结束事件
     */
    private void sendDone(SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event()
                    .name("done")
                    .data(""));
            emitter.complete();
        } catch (IOException e) {
            log.error("发送结束事件失败", e);
            emitter.completeWithError(e);
        }
    }

    /**
     * 发送错误事件
     */
    private void sendError(SseEmitter emitter, String error) {
        try {
            emitter.send(SseEmitter.event()
                    .name("error")
                    .data(Map.of("message", error)));
            emitter.complete();
        } catch (IOException e) {
            log.error("发送错误事件失败", e);
            emitter.completeWithError(e);
        }
    }
}