package org.com.pravin.orders.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Optional;

@Getter
@Setter
public class CreateOrderRequestDto {

    @NotBlank(message = "Product Name is Required")
    private String productName;

    @NotNull
    @Min(value = 1, message = "Quantity must be atleast 1")
    private Integer quantity;

    @NotNull
    @DecimalMin(value = "0.1",message = "Price must be greater than zero")
    private BigDecimal price;

    public Optional<Object> stream() {
        return null;
    }
}
