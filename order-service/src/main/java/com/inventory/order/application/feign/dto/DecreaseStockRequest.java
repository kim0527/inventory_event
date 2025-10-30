package com.inventory.order.application.feign.dto;

import java.util.Map;

public record DecreaseStockRequest(
    Map<String,Integer> stockRequestMap
) {
}
