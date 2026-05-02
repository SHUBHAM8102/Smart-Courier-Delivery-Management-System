package com.smartcourier.admin.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "smartcourier.exchange";
    public static final String TRACKING_UPDATED_ROUTING_KEY = "tracking.updated";
    public static final String NOTIFICATION_QUEUE = "admin.notifications.queue";

    @Bean
    public DirectExchange smartCourierExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Binding trackingUpdatedBinding(Queue notificationQueue, DirectExchange smartCourierExchange) {
        return BindingBuilder.bind(notificationQueue).to(smartCourierExchange).with(TRACKING_UPDATED_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
