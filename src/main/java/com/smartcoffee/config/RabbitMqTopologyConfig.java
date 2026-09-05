package com.smartcoffee.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqTopologyConfig {

    public static final String BUSINESS_EXCHANGE =
            "smartcoffee.business.events";

    public static final String DEAD_EXCHANGE =
            "smartcoffee.deadletter";

    public static final String NOTIFICATION_QUEUE =
            "smartcoffee.notification";

    @Bean
    TopicExchange businessExchange() {
        return ExchangeBuilder
                .topicExchange(BUSINESS_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    DirectExchange deadExchange() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    Queue notificationQueue() {
        return QueueBuilder
                .durable(NOTIFICATION_QUEUE)
                .deadLetterExchange(DEAD_EXCHANGE)
                .deadLetterRoutingKey("notification.dead")
                .build();
    }

    @Bean
    Queue notificationDeadQueue() {
        return QueueBuilder
                .durable("smartcoffee.notification.dead")
                .build();
    }

    @Bean
    Declarables notificationBindings(
            TopicExchange businessExchange,
            DirectExchange deadExchange,
            Queue notificationQueue,
            Queue notificationDeadQueue) {

        return new Declarables(
                BindingBuilder
                        .bind(notificationQueue)
                        .to(businessExchange)
                        .with("order.ready.v1"),

                BindingBuilder
                        .bind(notificationQueue)
                        .to(businessExchange)
                        .with("payment.*.v1"),

                BindingBuilder
                        .bind(notificationQueue)
                        .to(businessExchange)
                        .with("loyalty.#"),

                BindingBuilder
                        .bind(notificationDeadQueue)
                        .to(deadExchange)
                        .with("notification.dead")
        );
    }
}