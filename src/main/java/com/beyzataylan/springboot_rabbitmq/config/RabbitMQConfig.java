package com.beyzataylan.springboot_rabbitmq.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RabbitProperties.class)
public class RabbitMQConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQConfig.class);

    private final RabbitProperties properties;

    public RabbitMQConfig(RabbitProperties properties) {
        this.properties = properties;
    }

    @Bean
    public Queue jsonQueue() {
        return new Queue(properties.getJsonQueueName());
    }

    @Bean
    public Queue queue() {
        return new Queue(properties.getQueueName());
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(properties.getExchangeName());
    }

    @Bean
    public Binding binding() {
        return BindingBuilder
                .bind(queue())
                .to(exchange())
                .with(properties.getRoutingKey());
    }

    @Bean
    public Binding jsonBinding() {
        return BindingBuilder
                .bind(jsonQueue())
                .to(exchange())
                .with(properties.getRoutingJsonKey());
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean(name = "textRabbitTemplate")
    public RabbitTemplate textRabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);
        template.setReturnsCallback(returned -> LOGGER.warn(
                "Message returned from broker (routing key: {}, replyCode: {}, replyText: {})",
                returned.getRoutingKey(), returned.getReplyCode(), returned.getReplyText()));
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                LOGGER.warn("Broker failed to ack published message: {}", cause);
            }
        });
        return template;
    }

    @Bean(name = "jsonRabbitTemplate")
    public RabbitTemplate jsonRabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);
        template.setMessageConverter(jsonMessageConverter);
        template.setReturnsCallback(returned -> LOGGER.warn(
                "JSON message returned from broker (routing key: {}, replyCode: {}, replyText: {})",
                returned.getRoutingKey(), returned.getReplyCode(), returned.getReplyText()));
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                LOGGER.warn("Broker failed to ack published JSON message: {}", cause);
            }
        });
        // Keep confirms on separate template so string traffic remains untouched. @Rtur2003
        return template;
    }
}
