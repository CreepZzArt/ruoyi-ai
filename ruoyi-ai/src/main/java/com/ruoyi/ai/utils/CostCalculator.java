package com.ruoyi.ai.utils;

import com.ruoyi.ai.domain.AiModel;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 费用计算器
 */
@Component
public class CostCalculator {

    private static final BigDecimal TOKEN_UNIT = new BigDecimal("1000");

    /**
     * 计算费用
     */
    public BigDecimal calculate(AiModel model, int promptTokens, int completionTokens) {
        if (model == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal inputPrice = model.getInputPrice() != null ? model.getInputPrice() : BigDecimal.ZERO;
        BigDecimal outputPrice = model.getOutputPrice() != null ? model.getOutputPrice() : BigDecimal.ZERO;

        // 输入费用 = (输入token数 / 1000) * 输入单价
        BigDecimal inputCost = BigDecimal.valueOf(promptTokens)
                .divide(TOKEN_UNIT, 10, RoundingMode.HALF_UP)
                .multiply(inputPrice);

        // 输出费用 = (输出token数 / 1000) * 输出单价
        BigDecimal outputCost = BigDecimal.valueOf(completionTokens)
                .divide(TOKEN_UNIT, 10, RoundingMode.HALF_UP)
                .multiply(outputPrice);

        // 总费用，保留6位小数
        return inputCost.add(outputCost).setScale(6, RoundingMode.HALF_UP);
    }

    /**
     * 格式化费用显示
     */
    public String formatCost(BigDecimal cost) {
        if (cost == null) return "0";
        if (cost.compareTo(BigDecimal.ZERO) == 0) return "0";
        if (cost.compareTo(new BigDecimal("0.000001")) < 0) {
            return "< 0.000001";
        }
        return cost.toPlainString();
    }
}