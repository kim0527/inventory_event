package com.inventory.product.presentation;

import com.inventory.product.domain.Product;
import com.inventory.product.presentation.request.DecreaseStockRequest;
import com.inventory.product.presentation.response.DecreaseStockResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class StockController {
  @PostMapping
  public ResponseEntity<DecreaseStockResponse> decreaseStocks(@RequestBody DecreaseStockRequest req) {

  }
}
