package org.example.jackpot.service.impl;

import org.example.jackpot.dto.CreateContributionRequest;
import org.example.jackpot.event.JackpotEvent;
import org.example.jackpot.exception.EntityNotFoundException;
import org.example.jackpot.kafka.JackpotContributionEventProducer;
import org.example.jackpot.model.ConfigurationType;
import org.example.jackpot.model.Jackpot;
import org.example.jackpot.model.JackpotContribution;
import org.example.jackpot.repository.JackpotContributionRepository;
import org.example.jackpot.repository.JackpotRepository;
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
class JackpotContributionServiceImplTest {

    @Mock
    private JackpotContributionEventProducer jackpotContributionEventProducer;
    @Mock
    private JackpotContributionRepository jackpotContributionRepository;
    @Mock
    private JackpotRepository jackpotRepository;

    @InjectMocks
    private JackpotContributionServiceImpl service;

    @Test
    void createContributionAsyncPublishesEvent() {
        UUID userId = UUID.randomUUID();
        CreateContributionRequest request = new CreateContributionRequest(1L, userId, 2L, new BigDecimal("50.00"));

        service.createContributionAsync(request);

        ArgumentCaptor<JackpotEvent> eventCaptor = ArgumentCaptor.forClass(JackpotEvent.class);
        verify(jackpotContributionEventProducer).publish(eventCaptor.capture());
        assertThat(eventCaptor.getValue())
                .isEqualTo(new JackpotEvent(1L, userId, 2L, new BigDecimal("50.00")));
    }

    @Test
    void contributeToJackpotUpdatesPoolAndPersistsContribution() {
        Jackpot jackpot = fixedJackpot(1L, "1000", "10");
        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(jackpot));
        when(jackpotContributionRepository.existsByBetIdAndJackpotId(10L, 1L)).thenReturn(false);

        UUID userId = UUID.randomUUID();
        service.contributeToJackpot(10L, userId, 1L, new BigDecimal("100.00"));

        assertThat(jackpot.getCurrentPoolValue()).isEqualByComparingTo("1010.00");

        ArgumentCaptor<JackpotContribution> contributionCaptor = ArgumentCaptor.forClass(JackpotContribution.class);
        verify(jackpotContributionRepository).save(contributionCaptor.capture());
        JackpotContribution contribution = contributionCaptor.getValue();
        assertThat(contribution.getBetId()).isEqualTo(10L);
        assertThat(contribution.getUserId()).isEqualTo(userId);
        assertThat(contribution.getJackpotId()).isEqualTo(1L);
        assertThat(contribution.getStakeAmount()).isEqualByComparingTo("100.00");
        assertThat(contribution.getContributionAmount()).isEqualByComparingTo("10.00");
        assertThat(contribution.getCurrentJackpotAmount()).isEqualByComparingTo("1010.00");
        verify(jackpotRepository).save(jackpot);
    }

    @Test
    void contributeToJackpotIsIdempotentForExistingBet() {
        when(jackpotRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(fixedJackpot(1L, "1000", "10")));
        when(jackpotContributionRepository.existsByBetIdAndJackpotId(10L, 1L)).thenReturn(true);

        service.contributeToJackpot(10L, UUID.randomUUID(), 1L, new BigDecimal("100.00"));

        verify(jackpotContributionRepository, never()).save(any());
        verify(jackpotRepository, never()).save(any());
    }

    @Test
    void contributeToJackpotThrowsWhenJackpotMissing() {
        when(jackpotRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.contributeToJackpot(1L, UUID.randomUUID(), 99L, new BigDecimal("10")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Jackpot with id 99 not found");
    }

    private Jackpot fixedJackpot(Long id, String poolValue, String contributionPercentage) {
        Jackpot jackpot = new Jackpot();
        jackpot.setId(id);
        jackpot.setInitialPoolValue(new BigDecimal(poolValue));
        jackpot.setCurrentPoolValue(new BigDecimal(poolValue));
        jackpot.setContributionPercentage(new BigDecimal(contributionPercentage));
        jackpot.setContributionType(ConfigurationType.FIXED);
        return jackpot;
    }
}
