package com.inventory.product.presentation;

import com.inventory.product.application.ProductService;
import com.inventory.product.domain.Product;
import com.inventory.product.presentation.request.CreateProductRequest;
import com.inventory.product.presentation.response.CreateProductResponse;
import com.inventory.product.presentation.response.FindAllProductsResponse;
import com.inventory.product.presentation.response.ProductResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
  private final ProductService productService;

  @PostMapping
  public ResponseEntity<CreateProductResponse> createProduct(@RequestBody CreateProductRequest request) {
    return ResponseEntity.ok(productService.createProduct(request.name(),request.quantity()));
  }

  @GetMapping
  public ResponseEntity<FindAllProductsResponse> getAllProducts() {
    return ResponseEntity.ok(new FindAllProductsResponse(productService.findAllProducts()));
  }
}
