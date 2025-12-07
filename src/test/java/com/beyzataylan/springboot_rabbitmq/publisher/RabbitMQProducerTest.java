package com.beyzataylan.springboot_rabbitmq.publisher;

import com.beyzataylan.springboot_rabbitmq.config.RabbitProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RabbitMQProducerTest {

    private AmqpTemplate amqpTemplate;
    private RabbitProperties properties;

    @BeforeEach
    void setUp() {
        amqpTemplate = mock(AmqpTemplate.class);
        properties = new RabbitProperties();
        properties.setExchangeName("exchange");
        properties.setRoutingKey("routing");
        properties.setQueueName("queue");
        properties.setJsonQueueName("jsonQueue");
        properties.setRoutingJsonKey("routingJson");
    }

    @Test
    void sendMessage_delegatesToTemplate() {
        RabbitMQProducer producer = new RabbitMQProducer(amqpTemplate, properties);

        producer.sendMessage("hello");

        verify(amqpTemplate).convertAndSend("exchange", "routing", "hello");
    }

    @Test
    void sendMessage_propagatesBrokerErrors() {
        RabbitMQProducer producer = new RabbitMQProducer(amqpTemplate, properties);
        doThrow(new AmqpException("fail")).when(amqpTemplate).convertAndSend("exchange", "routing", "hello");

        assertThatThrownBy(() -> producer.sendMessage("hello"))
                .isInstanceOf(AmqpException.class);
    }
}
