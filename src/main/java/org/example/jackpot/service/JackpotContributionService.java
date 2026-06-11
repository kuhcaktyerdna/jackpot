package org.example.jackpot.service;

import org.example.jackpot.dto.CreateContributionRequest;

import java.math.BigDecimal;
import java.util.UUID;

public interface JackpotContributionService {

    void createContributionAsync(CreateContributionRequest event);

    void contributeToJackpot(Long betId, UUID userId, Long jackpotId, BigDecimal betAmount);
}
