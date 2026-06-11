package org.example.jackpot.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.example.jackpot.event.JackpotEvent;
import org.example.jackpot.exception.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@Slf4j
public class KafkaConfig {

    @Value(value = "${kafka.topic}")
    private String topicName;

    @Value(value = "${kafka.dlt-topic}")
    private String dltTopicName;

    @Value(value = "${kafka.consumer.retry-interval-ms}")
    private long retryIntervalMs;

    @Value(value = "${kafka.consumer.max-retries}")
    private long maxRetries;

    @Bean
    public NewTopic jackpotBetsTopic() {
        return TopicBuilder
                .name(topicName)
                .partitions(2)
                .build();
    }

    @Bean
    public NewTopic jackpotBetsDltTopic() {
        return TopicBuilder
                .name(dltTopicName)
                .partitions(2)
                .build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, JackpotEvent> kafkaTemplate) {
        final DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, exception) -> {
                    log.error(
                            "Failed to process jackpot event after retries, forwarding to DLT topic '{}': key={}, payload={}, error={}",
                            dltTopicName,
                            record.key(),
                            record.value(),
                            exception.getMessage(),
                            exception
                    );
                    return new TopicPartition(dltTopicName, record.partition());
                }
        );

        final DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(retryIntervalMs, maxRetries)
        );
        errorHandler.addNotRetryableExceptions(
                EntityNotFoundException.class,
                IllegalArgumentException.class,
                DataIntegrityViolationException.class
        );
        return errorHandler;
    }

}
