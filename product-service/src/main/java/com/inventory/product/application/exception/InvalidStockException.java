package com.inventory.product.application.exception;

public class InvalidStockException extends RuntimeException {
  public InvalidStockException() {
    super();
  }
  public InvalidStockException(String message) {
    super(message);
  }
}
