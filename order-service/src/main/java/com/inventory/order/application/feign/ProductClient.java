package com.inventory.order.application.feign;

import com.inventory.order.application.feign.dto.DecreaseStockRequest;
import com.inventory.order.application.feign.dto.DecreaseStockResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "product-service")
public interface ProductClient {
  @PostMapping("/stocks")
  DecreaseStockResponse decreaseStock(DecreaseStockRequest request);
}


