package com.yarenkaplan.productinventory.dto;

import com.yarenkaplan.productinventory.dto.errors.ProductImportIssueDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductImportResponseDTO {
    private int totalRecords;
    private int successfulRecords;
    private int failedRecords;
    private int warningCount;
    private List<ProductResponseDTO> savedProducts;
    private List<ProductImportIssueDTO> issues;
}
