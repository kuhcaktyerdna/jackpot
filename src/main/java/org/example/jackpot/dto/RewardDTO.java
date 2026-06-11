package org.example.jackpot.dto;

import java.math.BigDecimal;

public record RewardDTO(
        boolean won,
        BigDecimal rewardAmount
) {
}
