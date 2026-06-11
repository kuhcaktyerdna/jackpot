package org.example.jackpot.kafka;

import org.example.jackpot.event.JackpotEvent;
import org.example.jackpot.service.JackpotContributionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class JackpotContributionEventConsumerTest {

    @Mock
    private JackpotContributionService jackpotContributionService;

    @InjectMocks
    private JackpotContributionEventConsumer consumer;

    @Test
    void consumeDelegatesToContributionService() {
        UUID userId = UUID.randomUUID();
        JackpotEvent event = new JackpotEvent(1L, userId, 2L, new BigDecimal("25.50"));

        consumer.consume(event);

        verify(jackpotContributionService).contributeToJackpot(1L, userId, 2L, new BigDecimal("25.50"));
    }
}
