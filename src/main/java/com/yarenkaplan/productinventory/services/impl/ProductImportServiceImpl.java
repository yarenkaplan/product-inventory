package com.yarenkaplan.productinventory.services.impl;

import com.yarenkaplan.productinventory.dto.ProductImportDTO;
import com.yarenkaplan.productinventory.dto.ProductImportResponseDTO;
import com.yarenkaplan.productinventory.dto.ProductResponseDTO;
import com.yarenkaplan.productinventory.dto.errors.ProductImportIssueDTO;
import com.yarenkaplan.productinventory.enums.ImportSeverity;
import com.yarenkaplan.productinventory.enums.InventoryStatus;
import com.yarenkaplan.productinventory.errors.CSVImportException;
import com.yarenkaplan.productinventory.services.ProductImportPersistenceService;
import com.yarenkaplan.productinventory.services.ProductImportService;
import jakarta.validation.ConstraintViolationException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ProductImportServiceImpl implements ProductImportService {

    private final ProductImportPersistenceService productImportPersistenceService;

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader()
            .setSkipHeaderRecord(true)
            .get();

    private static final Logger log = LoggerFactory.getLogger(ProductImportServiceImpl.class);

    public ProductImportServiceImpl(ProductImportPersistenceService productImportPersistenceService) {
        this.productImportPersistenceService = productImportPersistenceService;
    }

    @Override
    public int countProducts(MultipartFile file) throws IOException {
        try (
                Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);

                CSVParser parser = CSV_FORMAT.parse(reader);
        ) {
            int count = 0;

            for (CSVRecord record : parser) {
                count++;
            }
            return count;
        }
    }


    @Override
    public ProductImportResponseDTO importProductsFromCsv(MultipartFile file) throws IOException {
        log.info("CSV product import started.");

        List<ProductImportDTO> productImportDTOS = new ArrayList<>();
        List<ProductImportIssueDTO> productImportIssueDTOS = new ArrayList<>();
        int totalRecords = 0;

        try (
                Reader reader = new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                );
                CSVParser parser = CSV_FORMAT.parse(reader);
        ) {
            List<String> headers = parser.getHeaderNames();

            LinkedHashMap<String, String> headersMap = new LinkedHashMap<>();

            for (String header : headers) {
                String normalized = header
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9]", "");
                headersMap.put(normalized, header);
            }

            List<String> nameAliases = List.of("name", "productname", "itemname");
            String matchedNameHeader = findMatchingHeader(headersMap, nameAliases);
            validateRequiredHeader(matchedNameHeader, "name");

            List<String> priceAliases = List.of("discountedprice", "price", "itemprice");
            String matchedPriceHeader = findMatchingHeader(headersMap, priceAliases);

            List<String> descriptionAliases = List.of("description", "itemdescription");
            String matchedDescriptionHeader = findMatchingHeader(headersMap, descriptionAliases);

            List<String> categoryAliases = List.of("category", "categoryname", "itemcategory");
            String matchedCategoryHeader = findMatchingHeader(headersMap, categoryAliases);
            validateRequiredHeader(matchedCategoryHeader, "category");

            List<String> stockAliases = List.of("stock", "stockquantity", "stocklevel", "inventoryquantity");
            String matchedStockHeader = findMatchingHeader(headersMap, stockAliases);


            for (CSVRecord record : parser) {
                ProductImportDTO productImportDTO = new ProductImportDTO();

                productImportDTO.setRecordNumber(record.getRecordNumber());

                totalRecords++;

                String name = record.get(matchedNameHeader);
                if (!validateName(name, record.getRecordNumber(), productImportIssueDTOS)) {
                    continue;
                }
                productImportDTO.setName(name);

                String description = matchedDescriptionHeader == null ? null : record.get(matchedDescriptionHeader);
                description = normalizeDescription(description, record.getRecordNumber(), productImportIssueDTOS);
                productImportDTO.setDescription(description);

                productImportDTO.setCategoryName(record.get(matchedCategoryHeader));

                BigDecimal price;
                try {
                    price = matchedPriceHeader == null ? BigDecimal.ZERO : normalizePrice(new BigDecimal(record.get(matchedPriceHeader)), record.getRecordNumber(), productImportIssueDTOS);
                } catch (NumberFormatException e) {
                    ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                            record.getRecordNumber(),
                            "price",
                            "Invalid price format. Defaulted to 0.",
                            ImportSeverity.WARNING
                    );
                    productImportIssueDTOS.add(productImportIssueDTO);

                    price = BigDecimal.ZERO;
                }
                productImportDTO.setPrice(price);

                int stock = 0;
                try {
                    stock = matchedStockHeader == null ? 0 : Integer.parseInt(record.get(matchedStockHeader));
                } catch (NumberFormatException e) {
                    ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                            record.getRecordNumber(),
                            "stock",
                            "Invalid stock value. Defaulted to 0.",
                            ImportSeverity.WARNING
                    );
                    productImportIssueDTOS.add(productImportIssueDTO);

                    stock = 0;
                }
                stock = normalizeStock(stock, record.getRecordNumber(), productImportIssueDTOS);
                productImportDTO.setStock(stock);

                InventoryStatus status = stock > 0 ? InventoryStatus.ACTIVE : InventoryStatus.OUT_OF_STOCK;
                productImportDTO.setStatus(status);

                productImportDTOS.add(productImportDTO);

            }
        }


        List<ProductResponseDTO> savedProducts = new ArrayList<>();
        for (ProductImportDTO productImportDTO : productImportDTOS) {

            try {
                ProductResponseDTO productResponseDTO = productImportPersistenceService.persistProduct(productImportDTO);
                savedProducts.add(productResponseDTO);
            } catch (DataIntegrityViolationException | ConstraintViolationException exception) {
                log.warn("Product persistence failed for record {}",
                        productImportDTO.getRecordNumber(),
                        exception);

                ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                        productImportDTO.getRecordNumber(),
                        "product",
                        "Product data violates validation or database constraints.",
                        ImportSeverity.ERROR
                );
                productImportIssueDTOS.add(productImportIssueDTO);
            }
        }

        int successfulRecords = savedProducts.size();
        int failedRecords = totalRecords - successfulRecords;
        int warningCount = Math.toIntExact(productImportIssueDTOS.stream().filter(productImportIssueDTO -> productImportIssueDTO.getImportSeverity() == ImportSeverity.WARNING).count());

        log.info("CSV product import completed. Total: {} Successful: {} Failed: {} Warnings: {}",
                totalRecords,
                successfulRecords,
                failedRecords,
                warningCount);

        productImportIssueDTOS.sort(Comparator.comparing(ProductImportIssueDTO::getRecordNumber));

        return new ProductImportResponseDTO(
                totalRecords,
                successfulRecords,
                failedRecords,
                warningCount,
                savedProducts,
                productImportIssueDTOS
        );
    }


    private String findMatchingHeader(Map<String, String> headersMap, List<String> aliases) {
        for (String alias : aliases) {
            //exact match with containsKey
            if (headersMap.containsKey(alias)) {
                return headersMap.get(alias);
            }
        }
        return null;
    }

    private void validateRequiredHeader(String matchedHeader, String fieldName) {
        if (matchedHeader == null) {
            throw new CSVImportException(fieldName);
        }
    }

    private Integer normalizeStock(Integer stock, long recordNumber, List<ProductImportIssueDTO> issues) {
        if (stock == null) {
            return 0;
        }

        if (stock < 0) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "stock",
                    "Negative stock value. Defaulted to 0.",
                    ImportSeverity.WARNING
            );
            issues.add(productImportIssueDTO);

            return 0;
        }

        return stock;
    }

    private BigDecimal normalizePrice(BigDecimal price, long recordNumber, List<ProductImportIssueDTO> issues) {
        if (price == null) {
            return BigDecimal.ZERO;
        }

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "price",
                    "Negative price value. Defaulted to 0.",
                    ImportSeverity.WARNING
            );
            issues.add(productImportIssueDTO);
            return BigDecimal.ZERO;
        }

        return price;
    }

    private boolean validateName(String name, long recordNumber, List<ProductImportIssueDTO> issues) {
        if (name == null || name.isBlank() || name.length() < 2 || name.length() > 100) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "name",
                    "Product name must not be blank and must contain between 2 and 100 characters.",
                    ImportSeverity.ERROR
            );
            issues.add(productImportIssueDTO);
            return false;
        }

        return true;
    }

    private String normalizeDescription(String description, long recordNumber, List<ProductImportIssueDTO> issues) {
        if (description == null) {
            return null;
        }

        if (description.isBlank()) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "description",
                    "Description is not provided!",
                    ImportSeverity.WARNING
            );
            issues.add(productImportIssueDTO);

            return null;
        }

        if (description.length() == 1) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "description",
                    "Description is too short. Replaced with default description.",
                    ImportSeverity.WARNING
            );
            issues.add(productImportIssueDTO);

            description = "No description provided.";
            return description;
        }

        if (description.length() > 500) {
            ProductImportIssueDTO productImportIssueDTO = new ProductImportIssueDTO(
                    recordNumber,
                    "description",
                    "Description exceeds 500 characters. Truncated to 500 characters.",
                    ImportSeverity.WARNING
            );
            issues.add(productImportIssueDTO);

            description = description.substring(0, 500);
            return description;
        }

        return description;
    }

}
