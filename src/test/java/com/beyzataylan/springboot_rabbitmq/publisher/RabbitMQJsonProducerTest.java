package com.beyzataylan.springboot_rabbitmq.publisher;

import com.beyzataylan.springboot_rabbitmq.config.RabbitProperties;
import com.beyzataylan.springboot_rabbitmq.dto.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RabbitMQJsonProducerTest {

    private AmqpTemplate amqpTemplate;
    private RabbitProperties properties;

    @BeforeEach
    void setUp() {
        amqpTemplate = mock(AmqpTemplate.class);
        properties = new RabbitProperties();
        properties.setExchangeName("exchange");
        properties.setRoutingJsonKey("routingJson");
        properties.setJsonQueueName("jsonQueue");
        properties.setQueueName("queue");
        properties.setRoutingKey("routing");
    }

    @Test
    void sendJsonMessage_delegatesToTemplate() {
        RabbitMQJsonProducer producer = new RabbitMQJsonProducer(amqpTemplate, properties);
        User user = new User();
        user.setId(1);
        user.setFirstName("Jane");
        user.setLastName("Doe");

        producer.sendJsonMessage(user);

        verify(amqpTemplate).convertAndSend("exchange", "routingJson", user);
    }

    @Test
    void sendJsonMessage_propagatesBrokerErrors() {
        RabbitMQJsonProducer producer = new RabbitMQJsonProducer(amqpTemplate, properties);
        User user = new User();
        user.setId(1);
        user.setFirstName("Jane");
        user.setLastName("Doe");

        doThrow(new AmqpException("fail")).when(amqpTemplate).convertAndSend("exchange", "routingJson", user);

        assertThatThrownBy(() -> producer.sendJsonMessage(user))
                .isInstanceOf(AmqpException.class);
    }
}
