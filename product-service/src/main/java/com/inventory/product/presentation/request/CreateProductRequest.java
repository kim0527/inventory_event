package com.inventory.product.presentation.request;

import java.util.Map;

public record CreateProductRequest(
    String name,
    Integer quantity
) {
}
