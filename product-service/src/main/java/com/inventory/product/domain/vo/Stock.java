package com.inventory.product.domain.vo;

import com.inventory.product.application.exception.InvalidStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Stock {
  @Column(name = "quantity", nullable = false)
  private Integer quantity;

  public Stock(final Integer quantity) {
    validate(quantity);
    this.quantity = quantity;
  }

  public void decrease(final Integer decreaseQuantity) {
    validate(this.quantity - decreaseQuantity);
    this.quantity = this.quantity - decreaseQuantity;
  }

  private void validate(final Integer quantity) {
    if (quantity < 0) {
      throw new InvalidStockException();
    }
  }
}
