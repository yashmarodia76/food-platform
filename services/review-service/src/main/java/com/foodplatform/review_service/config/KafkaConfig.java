package com.foodplatform.review_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaConfig {

    @Bean
    public NewTopic reviewSubmittedTopic() {
        return TopicBuilder.name("review.submitted").partitions(3).replicas(1).build();
    }
}