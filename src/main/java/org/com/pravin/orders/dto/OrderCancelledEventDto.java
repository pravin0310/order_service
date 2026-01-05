package org.com.pravin.orders.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class OrderCancelledEventDto {
    private Long orderId;
    private String productName;
    private Integer quantity;
}

