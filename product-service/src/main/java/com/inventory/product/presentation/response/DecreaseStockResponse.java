package com.inventory.product.presentation.response;

import com.inventory.product.presentation.request.DecreaseStockRequest;

public record DecreaseStockResponse(
    Boolean isSucceeded
) {
  public static DecreaseStockResponse success() {
    return new DecreaseStockResponse(Boolean.TRUE);
  }
  public static DecreaseStockResponse fail() {
    return new DecreaseStockResponse(Boolean.FALSE);
  }
}
