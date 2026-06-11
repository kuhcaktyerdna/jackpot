package org.example.jackpot.util;

import org.example.jackpot.model.ConfigurationType;
import org.example.jackpot.model.Jackpot;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RewardChanceCalculatorTest {

    @Test
    void calculateFixedRewardChance() {
        Jackpot jackpot = jackpot(ConfigurationType.FIXED, "1000", "1000", "5", null);

        assertThat(RewardChanceCalculator.calculate(jackpot))
                .isEqualByComparingTo("5");
    }

    @Test
    void calculateVariableAtInitialPoolUsesMinChance() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "1000", "1", "10000");

        assertThat(RewardChanceCalculator.calculate(jackpot))
                .isEqualByComparingTo("1.00");
    }

    @Test
    void calculateVariableAtPoolLimitReturnsOneHundred() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "10000", "1", "10000");

        assertThat(RewardChanceCalculator.calculate(jackpot))
                .isEqualByComparingTo("100");
    }

    @Test
    void calculateVariableBetweenInitialAndLimit() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "5500", "1", "10000");

        assertThat(RewardChanceCalculator.calculate(jackpot))
                .isEqualByComparingTo("50.50");
    }

    @Test
    void calculateVariableRejectsMissingPoolLimit() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "1000", "1", null);

        assertThatThrownBy(() -> RewardChanceCalculator.calculate(jackpot))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("poolLimit is required for VARIABLE reward type");
    }

    private Jackpot jackpot(
            ConfigurationType rewardType,
            String initialPool,
            String currentPool,
            String rewardPercentage,
            String poolLimit
    ) {
        Jackpot jackpot = new Jackpot();
        jackpot.setRewardType(rewardType);
        jackpot.setInitialPoolValue(new BigDecimal(initialPool));
        jackpot.setCurrentPoolValue(new BigDecimal(currentPool));
        jackpot.setRewardPercentage(new BigDecimal(rewardPercentage));
        if (poolLimit != null) {
            jackpot.setPoolLimit(new BigDecimal(poolLimit));
        }
        return jackpot;
    }
}
