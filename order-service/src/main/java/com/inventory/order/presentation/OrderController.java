package com.inventory.order.presentation;

import com.inventory.order.application.OrderService;
import com.inventory.order.presentation.request.CreateOrderRequest;
import com.inventory.order.presentation.request.ItemDto;
import com.inventory.order.presentation.response.CreateOrderResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService orderService;

  @PostMapping
  public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest req) {
    Map<String, Integer> itemMap = req.items().stream()
        .collect(Collectors.toMap(ItemDto::productId, ItemDto::quantity));
    return ResponseEntity.ok(orderService.createOrder(itemMap));
  }
}
