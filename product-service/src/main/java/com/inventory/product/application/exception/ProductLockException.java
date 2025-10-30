package com.inventory.product.application.exception;

public class ProductLockException extends RuntimeException {
  public ProductLockException() {
    super();
  }
  public ProductLockException(String message) {
    super(message);
  }
}
