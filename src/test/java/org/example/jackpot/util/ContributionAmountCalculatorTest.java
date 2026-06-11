package org.example.jackpot.util;

import org.example.jackpot.model.ConfigurationType;
import org.example.jackpot.model.Jackpot;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContributionAmountCalculatorTest {

    @Test
    void calculateFixedPercentage() {
        Jackpot jackpot = jackpot(ConfigurationType.FIXED, "1000", "1000", "10", null);

        assertThat(ContributionAmountCalculator.calculate(jackpot, new BigDecimal("200.00")))
                .isEqualByComparingTo("20.00");
    }

    @Test
    void calculateVariableAtInitialPoolUsesMaxPercentage() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "1000", "10", "10000");

        assertThat(ContributionAmountCalculator.calculate(jackpot, new BigDecimal("100.00")))
                .isEqualByComparingTo("10.00");
    }

    @Test
    void calculateVariableAtPoolLimitReturnsZero() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "10000", "10", "10000");

        assertThat(ContributionAmountCalculator.calculate(jackpot, new BigDecimal("100.00")))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void calculateVariableBetweenInitialAndLimit() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "5500", "10", "10000");

        assertThat(ContributionAmountCalculator.calculate(jackpot, new BigDecimal("100.00")))
                .isEqualByComparingTo("5.00");
    }

    @Test
    void calculateVariableRejectsInvalidPoolLimit() {
        Jackpot jackpot = jackpot(ConfigurationType.VARIABLE, "1000", "1000", "10", "1000");

        assertThatThrownBy(() -> ContributionAmountCalculator.calculate(jackpot, new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("poolLimit must be greater than initialPoolValue");
    }

    private Jackpot jackpot(
            ConfigurationType contributionType,
            String initialPool,
            String currentPool,
            String contributionPercentage,
            String poolLimit
    ) {
        Jackpot jackpot = new Jackpot();
        jackpot.setContributionType(contributionType);
        jackpot.setInitialPoolValue(new BigDecimal(initialPool));
        jackpot.setCurrentPoolValue(new BigDecimal(currentPool));
        jackpot.setContributionPercentage(new BigDecimal(contributionPercentage));
        if (poolLimit != null) {
            jackpot.setPoolLimit(new BigDecimal(poolLimit));
        }
        return jackpot;
    }
}
