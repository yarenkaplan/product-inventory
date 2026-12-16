package com.yarenkaplan.productinventory.services;

import com.yarenkaplan.productinventory.dto.ProductImportDTO;
import com.yarenkaplan.productinventory.dto.ProductResponseDTO;

public interface ProductImportPersistenceService {
    ProductResponseDTO persistProduct(ProductImportDTO productImportDTO);

}