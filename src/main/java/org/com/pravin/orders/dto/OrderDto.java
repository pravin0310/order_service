package org.com.pravin.orders.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {
    private String productName;
    private Integer quantity;
    private BigDecimal price;
}
