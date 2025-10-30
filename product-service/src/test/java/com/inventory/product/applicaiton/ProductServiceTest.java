package com.inventory.product.applicaiton;

import static org.assertj.core.api.Assertions.assertThat;

import com.inventory.product.application.ProductService;
import com.inventory.product.domain.Product;
import com.inventory.product.persistence.repository.ProductRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "eureka.client.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "redisson.host=localhost",
    "redisson.port=6379"
})
@DisplayName("재고 차감 동시성 테스트")
class ProductServiceTest {

  @Autowired
  private ProductService productService;

  @Autowired
  private ProductRepository productRepository;

  private String productId;
  private static final int INITIAL_STOCK = 1200;
  private static final int CONCURRENT_REQUESTS = 100;
  private static final int QUANTITY_PER_REQUEST = 12;

  @BeforeEach
  void setUp() {
    // Given: 재고 1200개인 상품 생성
    Product product = Product.of("테스트 상품", INITIAL_STOCK);
    Product savedProduct = productRepository.save(product);
    productId = savedProduct.getId().toString();
  }

  @AfterEach
  void tearDown() {
    productRepository.deleteAll();
  }

  @Test
  @DisplayName("100명이 동시에 12개씩 주문하면 1200개 재고가 모두 차감되어 0개가 된다")
  void decreaseStock_concurrently_shouldResultInZeroStock() throws InterruptedException {
    // Given
    ExecutorService executorService = Executors.newFixedThreadPool(CONCURRENT_REQUESTS);
    CountDownLatch latch = new CountDownLatch(CONCURRENT_REQUESTS);
    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    // When: 100명이 동시에 재고 차감 요청
    for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
      executorService.submit(() -> {
        try {
          Map<String, Integer> stockRequestMap = new HashMap<>();
          stockRequestMap.put(productId, QUANTITY_PER_REQUEST);

          Boolean result = productService.decreaseStock(stockRequestMap);

          if (result) {
            successCount.incrementAndGet();
          } else {
            failCount.incrementAndGet();
          }
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // Then: 결과 검증
    Product product = productRepository.findById(UUID.fromString(productId)).orElseThrow();

    assertThat(product.getStock().getQuantity())
        .as("최종 재고는 0개여야 함")
        .isEqualTo(0);

    assertThat(successCount.get())
        .as("성공한 요청은 100개여야 함")
        .isEqualTo(CONCURRENT_REQUESTS);

    assertThat(failCount.get())
        .as("실패한 요청은 0개여야 함")
        .isEqualTo(0);

    int totalDecreasedQuantity = successCount.get() * QUANTITY_PER_REQUEST;
    assertThat(totalDecreasedQuantity)
        .as("총 차감된 수량은 1200개여야 함")
        .isEqualTo(INITIAL_STOCK);
  }


  @Test
  @DisplayName("여러 상품을 동시에 주문할 때 재고가 정확히 차감되어야 한다")
  void decreaseStock_multipleProducts_shouldDecreaseProperly() throws InterruptedException {
    // Given: 3개 상품 각각 재고 120개
    Product product2 = Product.of("상품2", 120);
    Product product3 = Product.of("상품3", 120);
    Product savedProduct2 = productRepository.save(product2);
    Product savedProduct3 = productRepository.save(product3);

    String productId2 = savedProduct2.getId().toString();
    String productId3 = savedProduct3.getId().toString();

    ExecutorService executorService = Executors.newFixedThreadPool(30);
    CountDownLatch latch = new CountDownLatch(30);
    AtomicInteger successCount = new AtomicInteger(0);

    // When: 30명이 동시에 3개 상품을 각 4개씩 주문 (총 120개 차감)
    for (int i = 0; i < 30; i++) {
      executorService.submit(() -> {
        try {
          Map<String, Integer> stockRequestMap = new HashMap<>();
          stockRequestMap.put(productId, 4);
          stockRequestMap.put(productId2, 4);
          stockRequestMap.put(productId3, 4);

          Boolean result = productService.decreaseStock(stockRequestMap);
          if (result) {
            successCount.incrementAndGet();
          }
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // Then
    Product result1 = productRepository.findById(UUID.fromString(productId)).orElseThrow();
    Product result2 = productRepository.findById(UUID.fromString(productId2)).orElseThrow();
    Product result3 = productRepository.findById(UUID.fromString(productId3)).orElseThrow();

    assertThat(result1.getStock().getQuantity())
        .as("상품1 재고는 1080개 남아있어야 함 (1200 - 120)")
        .isEqualTo(1080);

    assertThat(result2.getStock().getQuantity())
        .as("상품2 재고는 0개여야 함 (120 - 120)")
        .isEqualTo(0);

    assertThat(result3.getStock().getQuantity())
        .as("상품3 재고는 0개여야 함 (120 - 120)")
        .isEqualTo(0);

    assertThat(successCount.get())
        .as("30개 모두 성공해야 함")
        .isEqualTo(30);
  }

  @Test
  @DisplayName("재고보다 많은 동시 요청이 들어오면 일부는 실패해야 한다")
  void decreaseStock_whenExceedingStock_shouldPartiallyFail() throws InterruptedException {
    // Given: 재고 100개만 설정
    productRepository.deleteAll();
    Product product = Product.of("재고 부족 테스트 상품", 100);
    Product savedProduct = productRepository.save(product);
    String limitedProductId = savedProduct.getId().toString();

    // 동시 요청 수 10명, HikariCP max pool 10
    final int THREADS = 10;
    final int REQUEST_QUANTITY = 12; // 한 명당 주문 수량

    ExecutorService executorService = Executors.newFixedThreadPool(THREADS);
    CountDownLatch latch = new CountDownLatch(THREADS);
    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failCount = new AtomicInteger(0);

    // When: 10명이 동시에 12개씩 주문 (총 120개 요청, 재고 100개)
    for (int i = 0; i < THREADS; i++) {
      executorService.submit(() -> {
        try {
          Map<String, Integer> stockRequestMap = new HashMap<>();
          stockRequestMap.put(limitedProductId, REQUEST_QUANTITY);

          Boolean result = productService.decreaseStock(stockRequestMap);

          if (result) {
            successCount.incrementAndGet();
          } else {
            failCount.incrementAndGet();
          }
        } finally {
          latch.countDown();
        }
      });
    }

    latch.await();
    executorService.shutdown();

    // Then
    Product resultProduct = productRepository.findById(UUID.fromString(limitedProductId)).orElseThrow();

    assertThat(resultProduct.getStock().getQuantity())
        .as("재고는 음수가 되면 안됨")
        .isGreaterThanOrEqualTo(0);

    assertThat(successCount.get())
        .as("성공 건수는 8개 이하이어야 함 (100 / 12 = 8.xx)")
        .isLessThanOrEqualTo(8);

    assertThat(failCount.get())
        .as("실패 건수가 있어야 함")
        .isGreaterThan(0);

    assertThat(successCount.get() + failCount.get())
        .as("성공 + 실패 = 전체 요청 수")
        .isEqualTo(THREADS);
  }
}

