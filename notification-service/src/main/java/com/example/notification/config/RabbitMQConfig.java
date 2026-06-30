package com.example.notification.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE = "reservation_queue";

    @Bean
    public Queue queue() {
        return new Queue(QUEUE);
    }
}
