package org.example.jackpot.util;

import lombok.experimental.UtilityClass;
import org.example.jackpot.model.Jackpot;

import java.math.BigDecimal;
import java.math.RoundingMode;

@UtilityClass
public class ContributionAmountCalculator {

    public BigDecimal calculate(Jackpot jackpot, BigDecimal betAmount) {
        final BigDecimal percentage = calculatePercentage(jackpot);

        if (percentage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        return betAmount
                .multiply(percentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePercentage(Jackpot jackpot) {
        return switch (jackpot.getContributionType()) {
            case FIXED -> jackpot.getContributionPercentage()
                    .setScale(2, RoundingMode.HALF_UP);
            case VARIABLE -> calculateVariablePercentage(jackpot);
        };
    }

    private BigDecimal calculateVariablePercentage(Jackpot jackpot) {
        validateVariableConfig(jackpot);

        final BigDecimal current = jackpot.getCurrentPoolValue();
        final BigDecimal initial = jackpot.getInitialPoolValue();
        final BigDecimal limit = jackpot.getPoolLimit();
        final BigDecimal maxPercentage = jackpot.getContributionPercentage();

        if (current.compareTo(limit) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        if (current.compareTo(initial) <= 0) {
            return maxPercentage.setScale(2, RoundingMode.HALF_UP);
        }

        // factor = (currentPool - initialPool) / (poolLimit - initialPool)
        final BigDecimal factor = current.subtract(initial)
                .divide(limit.subtract(initial), 6, RoundingMode.HALF_UP);

        // percentage = maxPercentage - factor * maxPercentage
        return maxPercentage
                .subtract(factor.multiply(maxPercentage))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void validateVariableConfig(Jackpot jackpot) {
        if (jackpot.getPoolLimit() == null) {
            throw new IllegalArgumentException("poolLimit is required for VARIABLE contribution type");
        }
        if (jackpot.getPoolLimit().compareTo(jackpot.getInitialPoolValue()) <= 0) {
            throw new IllegalArgumentException("poolLimit must be greater than initialPoolValue");
        }
        if (jackpot.getContributionPercentage() == null
                || jackpot.getContributionPercentage().compareTo(BigDecimal.ZERO) <= 0
                || jackpot.getContributionPercentage().compareTo(BigDecimal.valueOf(100)) >= 0) {
            throw new IllegalArgumentException("contributionPercentage must be between 0 and 100 exclusive");
        }
    }
}
