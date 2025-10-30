package com.inventory.product.presentation;

import com.inventory.product.application.ProductService;
import com.inventory.product.presentation.request.DecreaseStockRequest;
import com.inventory.product.presentation.response.DecreaseStockResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stocks")
public class StockController {

  private final ProductService productService;

  @PostMapping
  public ResponseEntity<DecreaseStockResponse> decreaseStocks(@RequestBody DecreaseStockRequest req) {
    Boolean result = productService.decreaseStock(req.stockRequestMap());
    return ResponseEntity.ok(new DecreaseStockResponse(result));
  }
}
