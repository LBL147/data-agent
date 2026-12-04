package com.pangruixin.llm.mentor.agentx.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.support.ToolCallbacks;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;

class RelativeGrowthToolTest {
    private final RelativeGrowthTool tool = new RelativeGrowthTool();

    @Test
    void returnsTheZeroBaselineResultBeforeDoingArithmetic() {
        BigDecimal current = spy(new BigDecimal("9.98"));

        var result = tool.calculateRelativeGrowth(new BigDecimal("0.00"), current);

        assertNull(result.growthRatePct());
        assertEquals("zero_baseline", result.reasonCode());
        verifyNoInteractions(current);
    }

    @Test
    void toolCallbackSerializesAnExplicitNullRate() throws Exception {
        var callback = ToolCallbacks.from(tool)[0];
        assertEquals("calculateRelativeGrowth", callback.getToolDefinition().name());

        var output = new ObjectMapper().readTree(callback.call("""
                {"baseAmount":0,"currentAmount":9.98}
                """));
        assertTrue(output.has("growth_rate_pct"));
        assertTrue(output.get("growth_rate_pct").isNull());
        assertEquals("zero_baseline", output.get("reason_code").asText());
    }

    @Test
    void usesTheSignedBaselineForANonZeroDenominator() {
        var result = tool.calculateRelativeGrowth(new BigDecimal("40"), new BigDecimal("50"));
        assertEquals(0, new BigDecimal("25").compareTo(result.growthRatePct()));
        assertNull(result.reasonCode());

        var decline = tool.calculateRelativeGrowth(new BigDecimal("40"), BigDecimal.ZERO);
        assertEquals(0, new BigDecimal("-100").compareTo(decline.growthRatePct()));
    }

    @Test
    void preservesTheExistingDailyAverageCalculation() {
        String result = new CalculateTool(new ObjectMapper()).calculate(
                "round(total_amount / paying_days, 2)", """
                {"total_amount":21.95,"paying_days":3}
                """);
        assertTrue(result.contains("= 7.32"), result);
        assertTrue(result.contains("total_amount=21.95"), result);
        assertTrue(result.contains("paying_days=3"), result);
    }
}
