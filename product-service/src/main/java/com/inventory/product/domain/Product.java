package com.inventory.product.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.sql.Types;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {
  @Id
  @UuidGenerator
  @JdbcTypeCode(Types.VARCHAR)
  @Column(length = 36, name = "order_id", nullable = false, unique = true)
  private UUID id;

  @Column(length = 36, name = "name", nullable = false)
  private String name;

  @Column(name = "stock", nullable = false)
  private Integer stock;

}
