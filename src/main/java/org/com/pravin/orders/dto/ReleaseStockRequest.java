package org.com.pravin.orders.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReleaseStockRequest {
    private String productName;
    private Integer quantity;
}
