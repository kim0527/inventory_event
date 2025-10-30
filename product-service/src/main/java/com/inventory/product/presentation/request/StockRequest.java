package com.inventory.product.presentation.request;

public record StockRequest(
    String productId,
    Integer amount
) {
}
