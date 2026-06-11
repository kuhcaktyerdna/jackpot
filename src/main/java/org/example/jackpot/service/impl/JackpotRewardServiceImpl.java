package org.example.jackpot.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.example.jackpot.dto.EvaluateRewardRequest;
import org.example.jackpot.dto.RewardDTO;
import org.example.jackpot.exception.EntityNotFoundException;
import org.example.jackpot.model.Jackpot;
import org.example.jackpot.model.JackpotReward;
import org.example.jackpot.repository.JackpotContributionRepository;
import org.example.jackpot.repository.JackpotRepository;
import org.example.jackpot.repository.JackpotRewardRepository;
import org.example.jackpot.service.JackpotRewardService;
import org.example.jackpot.util.RewardChanceCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor
@Service
@Slf4j
public class JackpotRewardServiceImpl implements JackpotRewardService {

    private final JackpotRepository jackpotRepository;
    private final JackpotRewardRepository jackpotRewardRepository;
    private final JackpotContributionRepository jackpotContributionRepository;

    @Transactional
    @Override
    @SneakyThrows
    public RewardDTO evaluateReward(EvaluateRewardRequest request) {
        final Long betId = request.betId();
        final Long jackpotId = request.jackpotId();
        final UUID userId = request.userId();

        log.info("jackpotRepository.findByIdForUpdate start");
        final Jackpot jackpot = jackpotRepository.findByIdForUpdate(jackpotId)
                .orElseThrow(() -> new EntityNotFoundException(Jackpot.class, jackpotId));


        final Optional<JackpotReward> existingReward = jackpotRewardRepository.findByBetIdAndJackpotId(betId, jackpotId);
        if (existingReward.isPresent()) {
            final JackpotReward jackpotReward = existingReward.get();
            return new RewardDTO(jackpotReward.getRewardAmount().compareTo(BigDecimal.ZERO) > 0, jackpotReward.getRewardAmount());
        }

        if (!jackpotContributionRepository.existsByBetIdAndJackpotIdAndUserId(betId, jackpotId, userId)) {
            throw new EntityNotFoundException("No contribution found for betId=%s, jackpotId=%s and userId=%s".formatted(betId, jackpotId, userId));
        }

        final BigDecimal rewardChance = RewardChanceCalculator.calculate(jackpot);
        final boolean won = ThreadLocalRandom.current().nextDouble(100.0) < rewardChance.doubleValue();

        final BigDecimal rewardAmount = won ? jackpot.getCurrentPoolValue() : BigDecimal.ZERO.setScale(2);

        final JackpotReward reward = new JackpotReward();
        reward.setBetId(betId);
        reward.setUserId(userId);
        reward.setJackpotId(jackpotId);
        reward.setRewardAmount(rewardAmount);
        jackpotRewardRepository.save(reward);
        log.info("jackpotRepository.findByIdForUpdate end");

        if (won) {
            jackpot.setCurrentPoolValue(jackpot.getInitialPoolValue());
            jackpotRepository.save(jackpot);
        }
        log.info("jackpotRepository.save end");
        return new RewardDTO(won, rewardAmount);
    }
}
