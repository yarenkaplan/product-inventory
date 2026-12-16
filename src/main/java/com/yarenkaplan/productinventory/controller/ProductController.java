package com.yarenkaplan.productinventory.controller;

import com.yarenkaplan.productinventory.dto.ProductImportResponseDTO;
import com.yarenkaplan.productinventory.dto.ProductResponseDTO;
import com.yarenkaplan.productinventory.enums.InventoryStatus;
import com.yarenkaplan.productinventory.requests.product.CreateProductRequest;
import com.yarenkaplan.productinventory.requests.product.FilterProductRequest;
import com.yarenkaplan.productinventory.requests.product.UpdateProductRequest;
import com.yarenkaplan.productinventory.services.ProductImportService;
import com.yarenkaplan.productinventory.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final ProductImportService productImportService;

    public ProductController(ProductService productService, ProductImportService productImportService) {
        this.productService = productService;
        this.productImportService = productImportService;
    }

    //post
    @PostMapping
    public void createProduct(@Valid @RequestBody CreateProductRequest createProductRequest) {
        productService.createProduct(createProductRequest);
    }

    //get all
    @GetMapping
    public Page<ProductResponseDTO> findAllProducts(Pageable pageable) {
        return productService.findAllProducts(pageable);
    }

    @GetMapping("/findProductsByOrderByUpdatedAtDesc")
    public List<ProductResponseDTO> findProductsByOrderByUpdatedAtDesc() {
        return productService.findProductsByOrderByUpdatedAtDesc();
    }

    //get all with category
    @GetMapping("/findAllWithCategory")
    public Page<ProductResponseDTO> findAllWithCategory(Pageable pageable) {
        return productService.findAllWithCategory(pageable);
    }

    @GetMapping("/statuses")
    public InventoryStatus[] findAllProductStatuses() {
        return productService.findAllProductStatuses();
    }

    //get active products
    @GetMapping("/findActiveProducts")
    public List<ProductResponseDTO> findActiveProducts() {
        return productService.findActiveProducts();
    }

    @GetMapping("/findProductsByStockGreaterThan/{stock}")
    public List<ProductResponseDTO> findProductsByStockGreaterThan(@PathVariable Integer stock) {
        return productService.findProductsByStockGreaterThan(stock);
    }

    //get products sorted by price
    @GetMapping("/findProductsSortedByPrice")
    public List<ProductResponseDTO> findProductsSortedByPrice() {
        return productService.findProductsSortedByPrice();
    }

    //get products sorted by price reverse order
    @GetMapping("/findProductsSortedByPriceReverseOrder")
    public List<ProductResponseDTO> findProductsSortedByPriceReverseOrder() {
        return productService.findProductsSortedByPriceReverseOrder();
    }

    @GetMapping("/findProductsByPriceBetween/{minPrice}/{maxPrice}")
    public List<ProductResponseDTO> findProductsByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return productService.findProductsByPriceBetween(minPrice, maxPrice);
    }

    //get by id
    @GetMapping("/{id}")
    public ProductResponseDTO findProductById(@PathVariable Long id) {
        return productService.findProductById(id);
    }

    @GetMapping("/findProductsByCategoryId/{categoryId}")
    public List<ProductResponseDTO> findProductsByCategoryId(@PathVariable Long categoryId) {
        return productService.findProductsByCategoryId(categoryId);
    }

    @GetMapping("/findProductsByNameContainingIgnoreCase/{name}")
    public List<ProductResponseDTO> findProductsByNameContainingIgnoreCase(@PathVariable String name) {
        return productService.findProductsByNameContainingIgnoreCase(name);
    }

    //put
    @PutMapping("/{id}")
    public void updateProductById(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest updateProductRequest) {
        productService.updateProductById(id, updateProductRequest.getName(), updateProductRequest.getDescription(), updateProductRequest.getPrice(), updateProductRequest.getStock(), updateProductRequest.getStatus(), updateProductRequest.getCategoryId());
    }

    //delete
    @DeleteMapping("/{id}")
    public void deleteProductById(@PathVariable Long id) {
        productService.deleteProductById(id);
    }

    @DeleteMapping
    public void deleteAllProducts() {
        productService.deleteAllProducts();
    }

    @GetMapping("/filterProducts")
    public List<ProductResponseDTO> filterProducts(@Valid FilterProductRequest filterProductRequest) {
        return productService.filterProducts(filterProductRequest);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImportResponseDTO> importProductsFromCsv(@RequestParam("file") MultipartFile file) throws IOException {
        ProductImportResponseDTO productImportResponseDTO = productImportService.importProductsFromCsv(file);

        return ResponseEntity.ok(productImportResponseDTO);
    }
}
