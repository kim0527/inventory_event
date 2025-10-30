package com.inventory.order.application.feign.dto;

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
