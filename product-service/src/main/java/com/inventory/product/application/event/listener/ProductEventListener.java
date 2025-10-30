package com.inventory.product.application.event.listener;

import com.inventory.product.application.RedissonLockService;
import com.inventory.product.application.event.ProductUnlockEvent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventListener {
  private final RedissonLockService redissonLockService;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void unLock(ProductUnlockEvent event) {
    log.info("Product unlock 이벤트 수집 완료");
    List<String> productIds = event.getProductIds();
    redissonLockService.unLockAll(productIds);
  }
}

