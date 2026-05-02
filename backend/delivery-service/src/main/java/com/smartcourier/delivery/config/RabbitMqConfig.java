package com.smartcourier.delivery.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "smartcourier.exchange";
    public static final String DELIVERY_CREATED_ROUTING_KEY = "delivery.created";
    public static final String DELIVERY_STATUS_UPDATED_ROUTING_KEY = "delivery.status.updated";

    @Bean
    public DirectExchange smartCourierExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
