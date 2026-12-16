package com.yarenkaplan.productinventory.dto;

import com.yarenkaplan.productinventory.enums.InventoryStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductImportDTO {
    private Long recordNumber;
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private InventoryStatus status;
    private String categoryName;
}