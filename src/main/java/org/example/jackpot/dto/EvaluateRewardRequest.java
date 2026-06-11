package org.example.jackpot.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record EvaluateRewardRequest(
        @NotNull @Positive Long betId,
        @NotNull UUID userId,
        @NotNull @Positive Long jackpotId
) {
}
