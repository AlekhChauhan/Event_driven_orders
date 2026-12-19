package com.ecommerce.notification.service;

import com.ecommerce.notification.dto.InventoryResultEvent;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationListener{
    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final ObjectMapper objectMapper;

    public NotificationListener(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "inventory-events", groupId = "notification-service-group")
    public void onInventoryUpdate(String message) {
        try {
            InventoryResultEvent event = objectMapper.readValue(message, InventoryResultEvent.class);

            if ("RESERVED".equals(event.status())) {
                log.info("Notification sent -> Order #{} confirmed ({}x {}).",
                        event.orderId(), event.quantity(), event.skuCode());
            } else {
                log.warn("Notification sent -> Order #{} failed: {} is out of stock.",
                        event.orderId(), event.skuCode());
            }
        } catch (Exception e) {
            log.error("Could not parse inventory event: {}", message, e);
        }
    }
}
