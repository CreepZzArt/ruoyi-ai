package com.ruoyi.ai.monitor;

import com.ruoyi.ai.domain.dto.AiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AI监控组件
 */
@Component
public class AiMonitor {

    private static final Logger log = LoggerFactory.getLogger(AiMonitor.class);

    // 统计各模型调用次数
    private final Map<String, AtomicLong> modelCallCount = new ConcurrentHashMap<>();

    // 统计各厂商调用次数
    private final Map<String, AtomicLong> factoryCallCount = new ConcurrentHashMap<>();

    // 统计各API配置调用次数
    private final Map<Long, AtomicLong> apiConfigCallCount = new ConcurrentHashMap<>();

    // 统计异常次数
    private final AtomicLong errorCount = new AtomicLong();

    // 统计Token使用量
    private final AtomicLong totalTokens = new AtomicLong();

    // 统计费用（分）
    private final AtomicLong totalCostCents = new AtomicLong();

    // 统计响应时间
    private final AtomicLong totalResponseTime = new AtomicLong();
    private final AtomicLong totalCalls = new AtomicLong();

    /**
     * 记录成功调用
     */
    public void recordSuccess(String factoryCode, String modelName, Long apiConfigId,
                              AiResponse response, long responseTime) {
        // 记录模型调用次数
        if (modelName != null) {
            modelCallCount.computeIfAbsent(modelName, k -> new AtomicLong()).incrementAndGet();
        }

        // 记录厂商调用次数
        if (factoryCode != null) {
            factoryCallCount.computeIfAbsent(factoryCode, k -> new AtomicLong()).incrementAndGet();
        }

        // 记录API配置调用次数
        if (apiConfigId != null) {
            apiConfigCallCount.computeIfAbsent(apiConfigId, k -> new AtomicLong()).incrementAndGet();
        }

        // 记录Token使用量
        if (response.getTotalTokens() != null) {
            totalTokens.addAndGet(response.getTotalTokens());
        }

        // 记录费用（转换为分）
        if (response.getCost() != null) {
            long costCents = response.getCost().multiply(new BigDecimal("100")).longValue();
            totalCostCents.addAndGet(costCents);
        }

        // 记录响应时间
        totalResponseTime.addAndGet(responseTime);
        totalCalls.incrementAndGet();
    }

    /**
     * 记录失败调用
     */
    public void recordFailure(String factoryCode, String modelName) {
        errorCount.incrementAndGet();
        totalCalls.incrementAndGet();
    }

    /**
     * 每分钟打印统计信息
     */
    @Scheduled(cron = "0 * * * * ?")
    public void printStatistics() {
        long calls = totalCalls.get();
        long errors = errorCount.get();
        long tokens = totalTokens.get();
        long costCents = totalCostCents.get();
        long avgResponseTime = calls > 0 ? totalResponseTime.get() / calls : 0;

        log.info("\n========== AI监控统计(分钟) ==========");
        log.info("总调用次数: {}", calls);
        log.info("异常次数: {}", errors);
        log.info("异常率: {}%", calls > 0 ? String.format("%.2f", errors * 100.0 / calls) : "0");
        log.info("总Token数: {}", tokens);
        log.info("总费用: {}元", String.format("%.4f", costCents / 100.0));
        log.info("平均响应时间: {}ms", avgResponseTime);
        log.info("=====================================");

        // 打印各模型调用情况
        if (!modelCallCount.isEmpty()) {
            log.info("模型调用详情:");
            modelCallCount.forEach((model, count) ->
                    log.info("  {}: {}", model, count.get()));
        }
    }
}