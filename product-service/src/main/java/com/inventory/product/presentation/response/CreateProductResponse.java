package com.inventory.product.presentation.response;

import lombok.Builder;

@Builder
public record CreateProductResponse(
    String productId,
    String name,
    Integer quantity
) {
}
