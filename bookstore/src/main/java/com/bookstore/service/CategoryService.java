package com.bookstore.service;

import com.bookstore.dto.CategoryResponseDTO;
import com.bookstore.dto.CreateCategoryRequestDTO;
import java.util.List;

public interface CategoryService {

    List<CategoryResponseDTO> getAllCategories();

    void insertCategory(CreateCategoryRequestDTO request);

    boolean updateCategory(Integer categoryId, CreateCategoryRequestDTO request);

    boolean deleteCategory(Integer categoryId);
}
