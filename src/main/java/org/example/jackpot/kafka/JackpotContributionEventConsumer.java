package org.example.jackpot.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.jackpot.event.JackpotEvent;
import org.example.jackpot.service.JackpotContributionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class JackpotContributionEventConsumer {

    private final JackpotContributionService jackpotContributionService;

    @KafkaListener(topics = "${kafka.topic}")
    public void consume(JackpotEvent event) {
        log.info("Received jackpot event: {}", event);
        jackpotContributionService.contributeToJackpot(event.betId(), event.userId(), event.jackpotId(), event.betAmount());
    }

}
