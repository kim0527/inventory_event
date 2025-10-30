package com.inventory.product.application;

import com.inventory.product.application.event.ProductUnlockEvent;
import com.inventory.product.application.exception.InvalidProductIdException;
import com.inventory.product.application.exception.ProductLockException;
import com.inventory.product.application.exception.StockNotAvailableException;
import com.inventory.product.application.mapper.ProductDtoMapper;
import com.inventory.product.domain.Product;
import com.inventory.product.persistence.repository.ProductRepository;
import com.inventory.product.presentation.response.CreateProductResponse;
import com.inventory.product.presentation.response.ProductResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
  private final RedissonLockService redissonLockService;
  private final ProductRepository productRepository;
  private final ApplicationEventPublisher eventPublisher;

  @Transactional
  public Boolean decreaseStock(Map<String,Integer> stockRequestMap) {
    List<String> productIds = stockRequestMap.keySet().stream().toList();
    try {
      redissonLockService.lockAll(productIds);
      stockRequestMap.forEach((productId, amount) -> {
        Product product = findProduct(productId);
        product.getStock().decrease(amount);
        productRepository.save(product);
      });
    } catch (ProductLockException e) {
      log.warn("락 획득 실패: {}", e.getMessage());
      return Boolean.FALSE;
    } catch (InvalidProductIdException e) {
      log.warn("존재하지 않는 상품 ID: {}", e.getMessage());
      return Boolean.FALSE;
    } catch (StockNotAvailableException e) {
      log.warn("재고 부족: {}", e.getMessage());
      return Boolean.FALSE;
    }

    eventPublisher.publishEvent(new ProductUnlockEvent(this,productIds));
    log.info("Product unlock 이벤트 발행 완료");
    return Boolean.TRUE;
  }

  private Product findProduct(String productId) {
    return productRepository.findById(UUID.fromString(productId)).orElseThrow(InvalidProductIdException::new);
  }

  @Transactional
  public CreateProductResponse createProduct(String name, Integer quantity) {
    Product product = Product.of(name, quantity);
    return ProductDtoMapper.toCreateProductResponse(productRepository.save(product));
  }

  public List<ProductResponse> findAllProducts() {
    return productRepository.findAll().stream().map(ProductDtoMapper::toProductResponse).collect(Collectors.toList());
  }



}
