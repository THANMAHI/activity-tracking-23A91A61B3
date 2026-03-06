package com.example.producer.controller;

import com.example.producer.dto.UserActivityEvent;
import com.example.producer.config.RabbitMQConfig;
import jakarta.validation.Valid;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final RabbitTemplate rabbitTemplate;

    public EventController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/track")
    public ResponseEntity<String> trackEvent(@Valid @RequestBody UserActivityEvent event) {
        // Publish to RabbitMQ
        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, event);
        
        // Return 202 Accepted
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Event queued successfully");
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Producer is healthy");
    }
}