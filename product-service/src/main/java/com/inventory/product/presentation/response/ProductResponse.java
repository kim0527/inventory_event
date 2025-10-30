package com.inventory.product.presentation.response;

import lombok.Builder;

@Builder
public record ProductResponse(
    String productId,
    String name,
    Integer quantity
) {
}
