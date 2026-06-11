package org.example.jackpot.kafka;

import org.example.jackpot.event.JackpotEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class JackpotContributionEventProducer {

    private final KafkaTemplate<String, JackpotEvent> kafkaTemplate;

    @Value(value = "${kafka.topic}")
    private String topicName;

    public JackpotContributionEventProducer(KafkaTemplate<String, JackpotEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(JackpotEvent event) {
        kafkaTemplate.send(topicName, "%s-%s".formatted(event.betId(), event.jackpotId()), event);
    }
}
