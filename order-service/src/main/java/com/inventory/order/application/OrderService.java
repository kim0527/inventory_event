package com.inventory.order.application;

import com.inventory.order.application.feign.ProductClient;
import com.inventory.order.application.feign.dto.DecreaseStockRequest;
import com.inventory.order.application.feign.dto.DecreaseStockResponse;
import com.inventory.order.domain.Order;
import com.inventory.order.persistence.repository.OrderRepository;
import com.inventory.order.presentation.response.CreateOrderResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
  private final OrderRepository orderRepository;
  private final ProductClient productClient;

  public CreateOrderResponse createOrder(Map<String,Integer> stuff){
    DecreaseStockResponse res = productClient.decreaseStock(new DecreaseStockRequest(stuff));
    if(!res.isSucceeded()){
      return CreateOrderResponse.failByOutOfStock();
    }
    Integer totalAmount = stuff.values().stream().mapToInt(Integer::intValue).sum();
    orderRepository.save(Order.of(totalAmount));
    return CreateOrderResponse.success();
  }

}
