package com.smartcoffee.config;
import org.springframework.amqp.core.*; import org.springframework.context.annotation.*;
@Configuration public class RabbitMqConfig { public static final String EXCHANGE="smartcoffee.business.events"; @Bean TopicExchange businessExchange(){return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();} }
