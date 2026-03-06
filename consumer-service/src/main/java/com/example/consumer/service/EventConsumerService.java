package com.example.consumer.service;

import com.example.consumer.entity.UserActivity;
import com.example.consumer.repository.UserActivityRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class EventConsumerService {

    private final UserActivityRepository repository;
    private final ObjectMapper objectMapper;

    public EventConsumerService(UserActivityRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "user_activity_events")
    public void processEvent(Map<String, Object> eventData) {
        try {
            UserActivity activity = new UserActivity();
            activity.setUser_id((Integer) eventData.get("user_id"));
            activity.setEvent_type((String) eventData.get("event_type"));
            
            // Convert ISO string to LocalDateTime
            String ts = (String) eventData.get("timestamp");
            activity.setTimestamp(LocalDateTime.parse(ts, DateTimeFormatter.ISO_DATE_TIME));
            
            // Convert metadata Map to JSON string
            activity.setMetadata(objectMapper.writeValueAsString(eventData.get("metadata")));

            repository.save(activity);
            System.out.println("Event processed and saved: " + activity.getEvent_type());
        } catch (Exception e) {
            System.err.println("Error processing event: " + e.getMessage());
            // In a real system, you'd send this to a Dead Letter Queue
        }
    }
}