package com.ecommerce.inventory.dto;

public record OrderPlacedEvent(
        Long orderId,
        String skuCode,
        int quantity,
        double unitPrice
){}
