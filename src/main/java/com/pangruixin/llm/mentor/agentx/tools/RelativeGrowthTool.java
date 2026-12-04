package com.pangruixin.llm.mentor.agentx.tools;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;

@Component
public class RelativeGrowthTool {

    @Tool(name = "calculateRelativeGrowth",
            description = "计算两期相对增长率（环比、同比）。零基期返回 null 和 zero_baseline，其他情况使用 (本期 - 基期) / 基期 * 100。")
    public Result calculateRelativeGrowth(
            @ToolParam(description = "SQL 查得的基期金额") BigDecimal baseAmount,
            @ToolParam(description = "SQL 查得的本期金额") BigDecimal currentAmount) {
        if (baseAmount.signum() == 0) {
            return new Result(null, "zero_baseline");
        }
        BigDecimal growthRate = currentAmount.subtract(baseAmount).movePointRight(2)
                .divide(baseAmount, MathContext.DECIMAL128);
        return new Result(growthRate, null);
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record Result(
            @JsonProperty("growth_rate_pct") BigDecimal growthRatePct,
            @JsonProperty("reason_code") String reasonCode) {
    }
}
