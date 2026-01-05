package org.com.pravin.orders.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReserveStockRequest {
    private String productName;
    private Integer quantity;
}
