package org.example.jackpot.kafka;

import org.example.jackpot.event.JackpotEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class JackpotContributionEventProducerTest {

    private static final String TOPIC = "jackpot-bets";

    @Mock
    private KafkaTemplate<String, JackpotEvent> kafkaTemplate;

    private JackpotContributionEventProducer producer;

    @BeforeEach
    void setUp() {
        producer = new JackpotContributionEventProducer(kafkaTemplate);
        ReflectionTestUtils.setField(producer, "topicName", TOPIC);
    }

    @Test
    void publishSendsEventWithCompositeKey() {
        UUID userId = UUID.randomUUID();
        JackpotEvent event = new JackpotEvent(42L, userId, 7L, new BigDecimal("15.00"));

        producer.publish(event);

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<JackpotEvent> eventCaptor = ArgumentCaptor.forClass(JackpotEvent.class);
        verify(kafkaTemplate).send(org.mockito.ArgumentMatchers.eq(TOPIC), keyCaptor.capture(), eventCaptor.capture());
        assertThat(keyCaptor.getValue()).isEqualTo("42-7");
        assertThat(eventCaptor.getValue()).isEqualTo(event);
    }
}
