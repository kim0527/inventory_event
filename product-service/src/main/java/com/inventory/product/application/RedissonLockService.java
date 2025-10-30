package com.inventory.product.application;

import com.inventory.product.application.exception.ProductLockException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonLockService {

  private final RedissonClient redissonClient;

  public void lockAll(final List<String> productIds) {
    for (String productId : productIds) {
      RLock lock = redissonClient.getLock(productId);
      try {
        boolean isLocked = lock.tryLock(1000, 30, TimeUnit.SECONDS);
        if (!isLocked) {
          throw new ProductLockException("락 일부 획득에 실패했습니다.");
        }
      } catch (InterruptedException e) {
        throw new RuntimeException("락 처리 중 인터럽트가 발생했습니다.", e);
      }
    }
    log.info("성공적으로 모든 락을 획득했습니다.");
  }

  public void unLockAll(final List<String> productIds) {
    for (String productId : productIds) {
      RLock lock = redissonClient.getLock(productId);
      try {
        if (lock.isHeldByCurrentThread()) {
          lock.unlock();
        }
      } catch (Exception e) {
        throw new RuntimeException("락 일부 해제 중 오류 발생", e);
      }
    }
    log.info("성공적으로 모든 락을 해제했습니다.");
  }
}
