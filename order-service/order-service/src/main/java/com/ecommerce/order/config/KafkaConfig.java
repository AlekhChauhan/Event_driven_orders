package com.ecommerce.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
public class KafkaConfig {
    public static final String ORDER_TOPIC="order-events";
    public static final String INVENTORY_TOPIC="inventory-events";
    @Bean
    public NewTopic orderEventsTopic() {
        return TopicBuilder.name(ORDER_TOPIC).partitions(3).replicas(1).build();
    }
    @Bean
    public NewTopic inventoryEventsTopic() {
        return TopicBuilder.name(INVENTORY_TOPIC).partitions(3).replicas(1).build();
    }
}
