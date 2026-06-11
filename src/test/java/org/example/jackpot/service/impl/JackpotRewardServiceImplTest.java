package org.example.jackpot.service.impl;

import org.example.jackpot.dto.EvaluateRewardRequest;
import org.example.jackpot.dto.RewardDTO;
import org.example.jackpot.exception.EntityNotFoundException;
import org.example.jackpot.model.ConfigurationType;
import org.example.jackpot.model.Jackpot;
import org.example.jackpot.model.JackpotReward;
import org.example.jackpot.repository.JackpotContributionRepository;
import org.example.jackpot.repository.JackpotRepository;
import org.example.jackpot.repository.JackpotRewardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JackpotRewardServiceImplTest {

    @Mock
    private JackpotRepository jackpotRepository;
    @Mock
    private JackpotRewardRepository jackpotRewardRepository;
    @Mock
    private JackpotContributionRepository jackpotContributionRepository;

    @InjectMocks
    private JackpotRewardServiceImpl service;

    @Test
    void evaluateRewardReturnsExistingReward() {
        UUID userId = UUID.randomUUID();
        EvaluateRewardRequest request = new EvaluateRewardRequest(10L, userId, 1L);
        JackpotReward existingReward = new JackpotReward();
        existingReward.setRewardAmount(new BigDecimal("250.00"));

        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fixedJackpot(1L, "1000", "100")));
        when(jackpotRewardRepository.findByBetIdAndJackpotId(10L, 1L)).thenReturn(Optional.of(existingReward));

        RewardDTO result = service.evaluateReward(request);

        assertThat(result.won()).isTrue();
        assertThat(result.rewardAmount()).isEqualByComparingTo("250.00");
        verify(jackpotRewardRepository, never()).save(any());
    }

    @Test
    void evaluateRewardThrowsWhenJackpotMissing() {
        UUID userId = UUID.randomUUID();
        EvaluateRewardRequest request = new EvaluateRewardRequest(10L, userId, 99L);

        when(jackpotRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.evaluateReward(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Jackpot with id 99 not found");
    }

    @Test
    void evaluateRewardThrowsWhenContributionMissing() {
        UUID userId = UUID.randomUUID();
        EvaluateRewardRequest request = new EvaluateRewardRequest(10L, userId, 1L);

        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fixedJackpot(1L, "1000", "5")));
        when(jackpotRewardRepository.findByBetIdAndJackpotId(10L, 1L)).thenReturn(Optional.empty());
        when(jackpotContributionRepository.existsByBetIdAndJackpotIdAndUserId(10L, 1L, userId)).thenReturn(false);

        assertThatThrownBy(() -> service.evaluateReward(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("No contribution found for betId=10, jackpotId=1 and userId=%s".formatted(userId));
    }

    @Test
    void evaluateRewardAwardsJackpotWhenChanceIsOneHundredPercent() {
        UUID userId = UUID.randomUUID();
        EvaluateRewardRequest request = new EvaluateRewardRequest(10L, userId, 1L);
        Jackpot jackpot = fixedJackpot(1L, "1500.00", "100");

        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(jackpot));
        when(jackpotRewardRepository.findByBetIdAndJackpotId(10L, 1L)).thenReturn(Optional.empty());
        when(jackpotContributionRepository.existsByBetIdAndJackpotIdAndUserId(10L, 1L, userId)).thenReturn(true);

        RewardDTO result = service.evaluateReward(request);

        assertThat(result.won()).isTrue();
        assertThat(result.rewardAmount()).isEqualByComparingTo("1500.00");
        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1000.00");

        ArgumentCaptor<JackpotReward> rewardCaptor = ArgumentCaptor.forClass(JackpotReward.class);
        verify(jackpotRewardRepository).save(rewardCaptor.capture());
        assertThat(rewardCaptor.getValue().getRewardAmount()).isEqualByComparingTo("1500.00");
        verify(jackpotRepository).save(jackpot);
    }

    @Test
    void evaluateRewardReturnsZeroWhenChanceIsZero() {
        UUID userId = UUID.randomUUID();
        EvaluateRewardRequest request = new EvaluateRewardRequest(10L, userId, 1L);
        Jackpot jackpot = fixedJackpot(1L, "1500.00", "0");

        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(jackpot));
        when(jackpotRewardRepository.findByBetIdAndJackpotId(10L, 1L)).thenReturn(Optional.empty());
        when(jackpotContributionRepository.existsByBetIdAndJackpotIdAndUserId(10L, 1L, userId)).thenReturn(true);

        RewardDTO result = service.evaluateReward(request);

        assertThat(result.won()).isFalse();
        assertThat(result.rewardAmount()).isEqualByComparingTo("0.00");
        verify(jackpotRepository, never()).save(any());
    }

    private Jackpot fixedJackpot(Long id, String poolValue, String rewardPercentage) {
        Jackpot jackpot = new Jackpot();
        jackpot.setId(id);
        jackpot.setInitialPoolValue(new BigDecimal("1000.00"));
        jackpot.setCurrentPoolValue(new BigDecimal(poolValue));
        jackpot.setRewardPercentage(new BigDecimal(rewardPercentage));
        jackpot.setRewardType(ConfigurationType.FIXED);
        return jackpot;
    }
}
