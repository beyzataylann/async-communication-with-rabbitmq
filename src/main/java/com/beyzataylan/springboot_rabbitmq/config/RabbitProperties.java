package com.beyzataylan.springboot_rabbitmq.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "rabbitmq")
public class RabbitProperties {

    @NotBlank
    private String queueName;

    @NotBlank
    private String exchangeName;

    @NotBlank
    private String routingKey;

    @NotBlank
    private String jsonQueueName;

    @NotBlank
    private String routingJsonKey;

    public String getQueueName() {
        return queueName;
    }

    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }

    public String getExchangeName() {
        return exchangeName;
    }

    public void setExchangeName(String exchangeName) {
        this.exchangeName = exchangeName;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }

    public String getJsonQueueName() {
        return jsonQueueName;
    }

    public void setJsonQueueName(String jsonQueueName) {
        this.jsonQueueName = jsonQueueName;
    }

    public String getRoutingJsonKey() {
        return routingJsonKey;
    }

    public void setRoutingJsonKey(String routingJsonKey) {
        this.routingJsonKey = routingJsonKey;
    }
}
