package com.foodplatform.order_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaConfig {

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name("order.created").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderStatusChangedTopic() {
        return TopicBuilder.name("order.status-changed").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderAcceptedTopic() {
        return TopicBuilder.name("order.accepted").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderRejectedTopic() {
        return TopicBuilder.name("order.rejected").partitions(3).replicas(1).build();
    }
}