package com.inventory.product.presentation.request;

import java.util.Map;
import java.util.UUID;

public record DecreaseStockRequest(
    Map<String,Integer> stockRequestMap
) {
}
