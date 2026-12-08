package com.toursphere.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OperationalUpdatePublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public OperationalUpdatePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishVisitorMetric(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/visitor-metrics", payload);
    }

    public void publishCapacityAlert(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/capacity-alerts", payload);
    }

    public void publishBookingEvent(Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/bookings", payload);
    }
}
