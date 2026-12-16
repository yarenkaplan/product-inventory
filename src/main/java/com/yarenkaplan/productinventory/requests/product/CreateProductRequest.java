package com.yarenkaplan.productinventory.requests.product;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreateProductRequest {

    @NotBlank
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotNull(message = "Price cannot be null!")
    @PositiveOrZero(message = "Price must be positive or zero!")
    private BigDecimal price;

    @NotNull(message = "Stock cannot be null!")
    @PositiveOrZero(message = "Stock must be positive or zero!")
    private int stock;

    private Long categoryId;
}
