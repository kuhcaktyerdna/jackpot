package org.example.jackpot.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateContributionRequest(
        @NotNull @Positive Long betId,
        @NotNull UUID userId,
        @NotNull @Positive Long jackpotId,
        @NotNull @Positive @DecimalMin(value = "0.01") BigDecimal betAmount
) {
}
