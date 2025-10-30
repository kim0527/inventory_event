package com.inventory.order.presentation;

import com.inventory.order.application.OrderService;
import com.inventory.order.presentation.dto.CreateOrderRequest;
import com.inventory.order.presentation.dto.CreateOrderResponse;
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

    return ResponseEntity.ok(CreateOrderResponse.success());
  }
}
