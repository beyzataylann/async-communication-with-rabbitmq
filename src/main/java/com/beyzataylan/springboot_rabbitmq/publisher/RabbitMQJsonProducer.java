package com.beyzataylan.springboot_rabbitmq.publisher;

import com.beyzataylan.springboot_rabbitmq.config.RabbitProperties;
import com.beyzataylan.springboot_rabbitmq.dto.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQJsonProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQJsonProducer.class);

    private final AmqpTemplate jsonTemplate;
    private final RabbitProperties properties;

    public RabbitMQJsonProducer(@Qualifier("jsonRabbitTemplate") AmqpTemplate jsonAmqpTemplate, RabbitProperties properties) {
        this.jsonTemplate = jsonAmqpTemplate;
        this.properties = properties;
    }

    public void sendJsonMessage(User user) {
        try {
            jsonTemplate.convertAndSend(properties.getExchangeName(), properties.getRoutingJsonKey(), user);
            LOGGER.info("JSON message sent to exchange '{}' with routing '{}'", properties.getExchangeName(), properties.getRoutingJsonKey());
        } catch (AmqpException ex) {
            LOGGER.error("Failed to send JSON message to exchange '{}' with routing '{}'", properties.getExchangeName(), properties.getRoutingJsonKey(), ex);
            throw ex;
        }
    }
}
