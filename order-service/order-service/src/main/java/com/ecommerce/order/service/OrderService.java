package com.ecommerce.order.service;

import com.ecommerce.order.config.KafkaConfig;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderPlacedEvent;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.repository.OrderRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderService {
    private static final Logger log=LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String,String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository,
                        KafkaTemplate<String,String> kafkaTemplate,
                        ObjectMapper objectMapper) {
        this.orderRepository=orderRepository;
        this.kafkaTemplate=kafkaTemplate;
        this.objectMapper=objectMapper;
    }

    public Order placeOrder(CreateOrderRequest request) {
        Order order=new Order(
                request.skuCode(),
                request.quantity(),
                request.unitPrice(),
                "PLACED"
        );

        Order savedOrder=orderRepository.save(order);
        publishOrderEvent(savedOrder);
        return savedOrder;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private void publishOrderEvent(Order order) {
        OrderPlacedEvent event=new OrderPlacedEvent(
                order.getId(),
                order.getSkuCode(),
                order.getQuantity(),
                order.getUnitPrice()
        );

        try {
            String payload=objectMapper.writeValueAsString(event);
            // Using orderId as the Kafka key keeps events for the same order in order
            kafkaTemplate.send(KafkaConfig.ORDER_TOPIC,String.valueOf(order.getId()),payload);
            log.info("Published OrderPlacedEvent for orderId={}",order.getId());
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to serialize order event", e);
        }
    }
}
