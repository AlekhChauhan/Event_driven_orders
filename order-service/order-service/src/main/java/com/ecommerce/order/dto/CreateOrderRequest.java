package com.ecommerce.order.dto;

public record CreateOrderRequest(
        String skuCode,
        int quantity,
        double unitPrice
) {}
