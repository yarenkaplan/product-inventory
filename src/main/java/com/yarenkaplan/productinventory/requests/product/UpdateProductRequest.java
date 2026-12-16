package com.yarenkaplan.productinventory.requests.product;

import com.yarenkaplan.productinventory.enums.InventoryStatus;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpdateProductRequest {
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @PositiveOrZero(message = "Price must be positive or zero!")
    private BigDecimal price;

    @PositiveOrZero(message = "Stock must be positive or zero!")
    private int stock;

    private InventoryStatus status;
    private Long categoryId;
}
