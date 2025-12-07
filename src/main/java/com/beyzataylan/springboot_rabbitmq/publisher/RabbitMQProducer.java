package com.beyzataylan.springboot_rabbitmq.publisher;

import com.beyzataylan.springboot_rabbitmq.config.RabbitProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQProducer.class);

    private final AmqpTemplate amqpTemplate;
    private final RabbitProperties properties;

    public RabbitMQProducer(@Qualifier("textRabbitTemplate") AmqpTemplate textAmqpTemplate, RabbitProperties properties) {
        this.amqpTemplate = textAmqpTemplate;
        this.properties = properties;
    }

    public void sendMessage(String message) {
        try {
            amqpTemplate.convertAndSend(properties.getExchangeName(), properties.getRoutingKey(), message);
            LOGGER.info("Message sent to exchange '{}' with routing '{}'", properties.getExchangeName(), properties.getRoutingKey());
        } catch (AmqpException ex) {
            LOGGER.error("Failed to send message to exchange '{}' with routing '{}'", properties.getExchangeName(), properties.getRoutingKey(), ex);
            throw ex;
        }
    }
}
