package com.inventory.product.application.mapper;

import com.inventory.product.domain.Product;
import com.inventory.product.presentation.response.CreateProductResponse;
import com.inventory.product.presentation.response.ProductResponse;

public class ProductDtoMapper {
  public static CreateProductResponse toCreateProductResponse(Product product) {
    return CreateProductResponse.builder()
        .productId(product.getId().toString())
        .name(product.getName())
        .quantity(product.getStock().getQuantity())
        .build();
  }

  public static ProductResponse toProductResponse(Product product) {
    return ProductResponse.builder()
        .productId(product.getId().toString())
        .name(product.getName())
        .quantity(product.getStock().getQuantity())
        .build();
  }
}
