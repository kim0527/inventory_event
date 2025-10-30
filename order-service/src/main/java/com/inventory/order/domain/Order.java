package com.inventory.order.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
public class Order {

  @Id
  @UuidGenerator
  @JdbcTypeCode(Types.VARCHAR)
  @Column(length = 36, name = "order_id", nullable = false, unique = true)
  private UUID id;

  @Column(name = "amount", nullable = false)
  private Integer amount;

  public static Order of(Integer amount) {
    return Order.builder().amount(amount).build();
  }

}
