package com.inventory.product.presentation.response;

import java.util.List;

public record FindAllProductsResponse(
    List<ProductResponse> products
) {
}
