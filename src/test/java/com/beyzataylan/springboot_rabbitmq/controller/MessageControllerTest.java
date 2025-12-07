package com.beyzataylan.springboot_rabbitmq.controller;

import com.beyzataylan.springboot_rabbitmq.dto.User;
import com.beyzataylan.springboot_rabbitmq.publisher.RabbitMQJsonProducer;
import com.beyzataylan.springboot_rabbitmq.publisher.RabbitMQProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(controllers = {MessageController.class, MessageJsonController.class, ApiExceptionHandler.class})
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RabbitMQProducer rabbitMQProducer;

    @MockBean
    private RabbitMQJsonProducer rabbitMQJsonProducer;

    @Test
    void publishTextMessage_ok() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/messages/publish").param("message", "hello"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("Message published to RabbitMQ."));

        verify(rabbitMQProducer).sendMessage("hello");
    }

    @Test
    void publishTextMessage_rejectsBlank() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/messages/publish").param("message", ""))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());

        verifyNoInteractions(rabbitMQProducer);
        verifyNoInteractions(rabbitMQJsonProducer);
    }

    @Test
    void publishJsonMessage_ok() throws Exception {
        User user = new User();
        user.setId(1);
        user.setFirstName("Jane");
        user.setLastName("Doe");

        mockMvc.perform(
                        MockMvcRequestBuilders.post("/api/messages/publish/json")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().string("JSON message published to RabbitMQ."));

        verify(rabbitMQJsonProducer).sendJsonMessage(user);
    }

    @Test
    void publishJsonMessage_rejectsMissingFields() throws Exception {
        User user = new User();
        user.setId(0);
        user.setFirstName("");
        user.setLastName("Doe");

        mockMvc.perform(
                        MockMvcRequestBuilders.post("/api/messages/publish/json")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.firstName").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.id").exists());

        verifyNoInteractions(rabbitMQJsonProducer);
        verifyNoInteractions(rabbitMQProducer);
    }
}
