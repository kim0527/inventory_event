package com.inventory.order.presentation.request;

public record ItemDto(
    String productId,
    Integer quantity
) {
}
