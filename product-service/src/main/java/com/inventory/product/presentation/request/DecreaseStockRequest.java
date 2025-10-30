package com.inventory.product.presentation.request;

import java.util.List;

public record DecreaseStockRequest(
    List<StockRequest> stockRequests
) {
}
