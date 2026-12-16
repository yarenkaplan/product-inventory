package com.yarenkaplan.productinventory.services;

import com.yarenkaplan.productinventory.dto.CategoryResponseDTO;
import com.yarenkaplan.productinventory.entity.Category;

import java.util.List;

public interface CategoryService {

    //CRUD
    void createCategory(String name, String description);

    Category createAndSaveCategory(String name, String description);

    Category resolveCategory(String name);

    void updateCategoryById(Long id, String name, String description);

    CategoryResponseDTO findCategoryById(Long id);

    List<CategoryResponseDTO> findAllCategories();

    void deleteCategoryById(Long id);

    void deleteAllCategories();
}
