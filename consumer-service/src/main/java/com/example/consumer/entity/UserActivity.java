package com.example.consumer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_activities")
@Data
public class UserActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer user_id;
    private String event_type;
    private LocalDateTime timestamp;

    @Column(columnDefinition = "JSON")
    private String metadata; // We will store this as a JSON string
}