package com.inventory.product.application.exception;

public class StockNotAvailableException extends RuntimeException {
  public StockNotAvailableException() {
    super();
  }
  public StockNotAvailableException(String message) {
    super(message);
  }
}
