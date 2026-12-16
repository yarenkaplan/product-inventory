package com.yarenkaplan.productinventory.services;

import com.yarenkaplan.productinventory.dto.ProductImportResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductImportService {
    public int countProducts(MultipartFile file) throws IOException;

    public ProductImportResponseDTO importProductsFromCsv(MultipartFile file) throws IOException;
}
