package com.beyzataylan.springboot_rabbitmq.controller;

import com.beyzataylan.springboot_rabbitmq.dto.User;
import com.beyzataylan.springboot_rabbitmq.publisher.RabbitMQJsonProducer;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
@Validated
public class MessageJsonController {
    private final RabbitMQJsonProducer rabbitMQJsonProducer;

    public MessageJsonController(RabbitMQJsonProducer rabbitMQJsonProducer) {
        this.rabbitMQJsonProducer = rabbitMQJsonProducer;
    }

    @PostMapping("/publish/json")
    public ResponseEntity<String> sendMessage(@Valid @RequestBody User user){
        rabbitMQJsonProducer.sendJsonMessage(user);
        return ResponseEntity.ok("JSON message published to RabbitMQ.");

    }
}
