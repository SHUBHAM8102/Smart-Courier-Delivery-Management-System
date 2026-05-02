package com.smartcourier.tracking.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "smartcourier.exchange";
    public static final String DELIVERY_CREATED_ROUTING_KEY = "delivery.created";
    public static final String DELIVERY_STATUS_UPDATED_ROUTING_KEY = "delivery.status.updated";
    public static final String TRACKING_UPDATED_ROUTING_KEY = "tracking.updated";
    public static final String TRACKING_QUEUE = "tracking.created.queue";
    public static final String TRACKING_STATUS_QUEUE = "tracking.status.queue";

    @Bean
    public DirectExchange smartCourierExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue trackingQueue() {
        return new Queue(TRACKING_QUEUE, true);
    }

    @Bean
    public Binding deliveryCreatedBinding(Queue trackingQueue, DirectExchange smartCourierExchange) {
        return BindingBuilder.bind(trackingQueue).to(smartCourierExchange).with(DELIVERY_CREATED_ROUTING_KEY);
    }

    @Bean
    public Queue trackingStatusQueue() {
        return new Queue(TRACKING_STATUS_QUEUE, true);
    }

    @Bean
    public Binding deliveryStatusUpdatedBinding(Queue trackingStatusQueue, DirectExchange smartCourierExchange) {
        return BindingBuilder.bind(trackingStatusQueue).to(smartCourierExchange).with(DELIVERY_STATUS_UPDATED_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
