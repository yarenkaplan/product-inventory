package com.yarenkaplan.productinventory.services.impl;

import com.yarenkaplan.productinventory.dto.ProductImportDTO;
import com.yarenkaplan.productinventory.dto.ProductResponseDTO;
import com.yarenkaplan.productinventory.entity.Category;
import com.yarenkaplan.productinventory.entity.Product;
import com.yarenkaplan.productinventory.mapper.ProductMapper;
import com.yarenkaplan.productinventory.repository.ProductRepository;
import com.yarenkaplan.productinventory.services.CategoryService;
import com.yarenkaplan.productinventory.services.ProductImportPersistenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductImportPersistenceServiceImpl implements ProductImportPersistenceService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductMapper productMapper;

    public ProductImportPersistenceServiceImpl(ProductRepository productRepository, CategoryService categoryService, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ProductResponseDTO persistProduct(ProductImportDTO productImportDTO) {
        Category category = categoryService.resolveCategory(productImportDTO.getCategoryName());

        Product product = new Product();
        product.setName(productImportDTO.getName());
        product.setDescription(productImportDTO.getDescription());
        product.setPrice(productImportDTO.getPrice());
        product.setStock(productImportDTO.getStock());
        product.setStatus(productImportDTO.getStatus());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        return productMapper.mapToResponseDTO(savedProduct);
    }
}
