package com.foodplatform.ai_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public DefaultErrorHandler errorHandler() {
        // 3 retries, one second apart, then skip. The summary is rebuilt on demand anyway.
        return new DefaultErrorHandler(new FixedBackOff(1000L, 3L));
    }
}