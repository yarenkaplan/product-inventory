package com.yarenkaplan.productinventory.mapper;

import com.yarenkaplan.productinventory.dto.ProductResponseDTO;
import com.yarenkaplan.productinventory.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {


    public ProductResponseDTO mapToResponseDTO(Product product) {
        Long categoryId = product.getCategory() != null ? product.getCategory().getId() : null;
        return new ProductResponseDTO(product.getId(), product.getName(), product.getDescription(), product.getPrice(), product.getStock(), product.getStatus(), categoryId);
    }
}
