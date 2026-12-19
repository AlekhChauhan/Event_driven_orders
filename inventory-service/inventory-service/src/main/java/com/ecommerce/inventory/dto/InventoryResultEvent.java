package com.ecommerce.inventory.dto;

public record InventoryResultEvent(
        Long orderId,
        String skuCode,
        int quantity,
        String status
)
{}
