package com.foodplatform.restaurant_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableScheduling
public class KafkaConfig {

    @Bean
    public NewTopic orderAcceptedTopic() {
        return TopicBuilder.name("order.accepted").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderRejectedTopic() {
        return TopicBuilder.name("order.rejected").partitions(3).replicas(1).build();
    }

    @Bean
    public DefaultErrorHandler errorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1000L, 3L));
    }
}