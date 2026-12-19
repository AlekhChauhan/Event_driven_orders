package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryResultEvent;
import com.ecommerce.inventory.dto.OrderPlacedEvent;
import com.ecommerce.inventory.model.InventoryItem;
import com.ecommerce.inventory.repository.InventoryRepository;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class InventoryService{
    private static final Logger log=LoggerFactory.getLogger(InventoryService.class);
    private static final String INVENTORY_TOPIC="inventory-events";

    private final InventoryRepository inventoryRepository;
    private final KafkaTemplate<String,String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public InventoryService(InventoryRepository inventoryRepository,
                            KafkaTemplate<String,String> kafkaTemplate,
                            ObjectMapper objectMapper){
        this.inventoryRepository=inventoryRepository;
        this.kafkaTemplate=kafkaTemplate;
        this.objectMapper=objectMapper;
    }

    @KafkaListener(topics="order-events",groupId="inventory-service-group")
    @Transactional
    public void handleOrderPlaced(String message){
        try{
            OrderPlacedEvent order=objectMapper.readValue(message, OrderPlacedEvent.class);
            String status=reserveStockIfAvailable(order);

            InventoryResultEvent result=new InventoryResultEvent(
                    order.orderId(),
                    order.skuCode(),
                    order.quantity(),
                    status
            );

            String payload=objectMapper.writeValueAsString(result);
            kafkaTemplate.send(INVENTORY_TOPIC, String.valueOf(order.orderId()),payload);
            log.info("Order {} inventory status: {}",order.orderId(), status);

        } catch (Exception e){
            log.error("Failed to process order event: {}", message, e);
        }
    }

    private String reserveStockIfAvailable(OrderPlacedEvent order){
        return inventoryRepository.findBySkuCode(order.skuCode())
                .filter(item ->item.hasEnoughStock(order.quantity()))
                .map(item ->{
                    item.deductStock(order.quantity());
                    inventoryRepository.save(item);
                    return "RESERVED";
                })
                .orElse("OUT_OF_STOCK");
    }

    public List<InventoryItem> getAllStock(){
        return inventoryRepository.findAll();
    }
}
