package org.example.jackpot.util;

import lombok.experimental.UtilityClass;
import org.example.jackpot.model.Jackpot;

import java.math.BigDecimal;
import java.math.RoundingMode;

@UtilityClass
public class RewardChanceCalculator {

    public BigDecimal calculate(Jackpot jackpot) {
        return switch (jackpot.getRewardType()) {
            case FIXED -> jackpot.getRewardPercentage();
            case VARIABLE -> calculateVariable(jackpot);
        };
    }

    private BigDecimal calculateVariable(Jackpot jackpot) {
        validateVariableConfig(jackpot);

        final BigDecimal current = jackpot.getCurrentPoolValue();
        final BigDecimal initial = jackpot.getInitialPoolValue();
        final BigDecimal limit = jackpot.getPoolLimit();
        final BigDecimal minChance = jackpot.getRewardPercentage();

        if (current.compareTo(limit) >= 0) {
            return BigDecimal.valueOf(100);
        }

        if (current.compareTo(initial) <= 0) {
            return minChance.setScale(2, RoundingMode.HALF_UP);
        }

        // factor = (currentPool - initialPool) / (poolLimit - initialPool)
        final BigDecimal factor = current.subtract(initial)
                .divide(limit.subtract(initial), 6, RoundingMode.HALF_UP);

        // chance = minChance + factor * (100 - minChance)
        final BigDecimal chance = minChance
                .add(factor.multiply(BigDecimal.valueOf(100).subtract(minChance)));

        return chance.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateVariableConfig(Jackpot jackpot) {
        if (jackpot.getPoolLimit() == null) {
            throw new IllegalArgumentException("poolLimit is required for VARIABLE reward type");
        }
        if (jackpot.getPoolLimit().compareTo(jackpot.getInitialPoolValue()) <= 0) {
            throw new IllegalArgumentException("poolLimit must be greater than initialPoolValue");
        }

        final BigDecimal rewardPercentage = jackpot.getRewardPercentage();
        if (rewardPercentage == null
                || rewardPercentage.compareTo(BigDecimal.ZERO) <= 0
                || rewardPercentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
            throw new IllegalArgumentException("rewardPercentage must be between 0 and 100 exclusive");
        }
    }

}
