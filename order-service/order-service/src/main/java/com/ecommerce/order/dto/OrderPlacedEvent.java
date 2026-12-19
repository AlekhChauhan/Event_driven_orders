package com.ecommerce.order.dto;

public record OrderPlacedEvent(
      Long orderId,
      String skuCode,
      int quantity,
      double unitPrice
) {}
