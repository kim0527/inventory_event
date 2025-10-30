package com.inventory.order.presentation.response;

public record CreateOrderResponse(
    boolean response,
    String message
) {
  public static CreateOrderResponse success() {
      return new CreateOrderResponse(true, "성공적으로 주문되었습니다.");
  }

  public static CreateOrderResponse failByOutOfStock() {
    return new CreateOrderResponse(false, "수량 부족으로 인해 주문되지 않았습니다.");
  }
}
