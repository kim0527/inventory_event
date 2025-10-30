package com.inventory.product.application.event;

import java.util.List;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ProductUnlockEvent extends ApplicationEvent {
  private final List<String> productIds;

  public ProductUnlockEvent(Object source, List<String> productIds) {
    super(source);
    this.productIds = productIds;
  }
}

