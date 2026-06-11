package org.example.jackpot.event;

import java.math.BigDecimal;
import java.util.UUID;

public record JackpotEvent(
        Long betId,
        UUID userId,
        Long jackpotId,
        BigDecimal betAmount
) {
}
