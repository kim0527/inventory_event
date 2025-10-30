package com.inventory.product.application.exception;

public class InvalidProductIdException extends RuntimeException {
  public InvalidProductIdException() {
    super();
  }
  public InvalidProductIdException(String message) {
    super(message);
  }
}
