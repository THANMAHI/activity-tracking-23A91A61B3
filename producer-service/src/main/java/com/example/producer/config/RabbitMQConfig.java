package com.example.producer.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "user_activity_events";

    @Bean
    public Queue eventQueue() {
        // This creates the queue in RabbitMQ if it doesn't exist
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonConverter() {
        // This ensures the message is sent as JSON instead of default Java serialization
        return new Jackson2JsonMessageConverter();
    }
}