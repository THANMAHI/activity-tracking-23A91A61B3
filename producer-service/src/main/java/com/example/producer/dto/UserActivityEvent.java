package com.example.producer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class UserActivityEvent {
    
    @NotNull(message = "user_id is required")
    private Integer user_id;

    @NotBlank(message = "event_type is required")
    private String event_type;

    @NotBlank(message = "timestamp is required")
    private String timestamp; // ISO 8601 format

    private Map<String, Object> metadata;
}