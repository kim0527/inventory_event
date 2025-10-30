package com.inventory.order.presentation.request;

import java.util.List;

public record CreateOrderRequest(
    List<ItemDto> items
) {
}
