package com.ecommerce.notification.dto;

public record InventoryResultEvent(
    Long orderId,
    String skuCode,
    int quantity,
    String status)
{}
