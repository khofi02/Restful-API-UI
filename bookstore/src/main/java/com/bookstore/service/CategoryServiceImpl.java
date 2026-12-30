package com.bookstore.service;

import com.bookstore.dto.CategoryResponseDTO;
import com.bookstore.dto.CreateCategoryRequestDTO;
import com.bookstore.model.Category;
import com.bookstore.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

    @Inject
    CategoryRepository categoryRepository;

    // Mengambil semua kategori
    @Override
    public List<CategoryResponseDTO> getAllCategories() {

        List<Category> categories = categoryRepository.getAllCategories();
        List<CategoryResponseDTO> result = new ArrayList<>();

        for (Category category : categories) {

            CategoryResponseDTO dto = new CategoryResponseDTO();

            dto.categoryId = category.categoryId;
            dto.categoryName = category.categoryName;
            dto.description = category.description;
            dto.createdAt = category.createdAt.format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            );            dto.createdBy = category.createdBy;

            result.add(dto);
        }

        return result;
    }

    // Menambahkan kategori
    @Override
    public void insertCategory(CreateCategoryRequestDTO request) {

        if (request == null || request.categoryName == null
                || request.categoryName.isBlank()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi");
        }

        String categoryName = request.categoryName.trim();

        if (categoryRepository.existsByCategoryName(categoryName)) {
            throw new IllegalArgumentException("Nama kategori sudah digunakan");
        }

        Category category = convertToCategory(request);
        category.categoryName = categoryName;

        category.createdAt = LocalDateTime.now();
        category.createdBy = null;

        categoryRepository.insertCategory(category);
    }

    // Mengubah kategori
    @Override
    public boolean updateCategory(Integer categoryId, CreateCategoryRequestDTO request) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid");
        }

        if (request == null || request.categoryName == null
                || request.categoryName.isBlank()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi");
        }

        String categoryName = request.categoryName.trim();

        if (categoryRepository.existsByCategoryNameAndIdNot(
                categoryName, categoryId)) {
            throw new IllegalArgumentException("Nama kategori sudah digunakan");
        }

        Category category = convertToCategory(request);
        category.categoryName = categoryName;

        return categoryRepository.updateCategory(categoryId, category);
    }

    // Menghapus kategori
    @Override
    public boolean deleteCategory(Integer categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid");
        }

        if (categoryRepository.existsBookByCategoryId(categoryId)) {
            throw new IllegalArgumentException(
                    "Kategori tidak dapat dihapus karena masih digunakan oleh buku"
            );
        }

        return categoryRepository.deleteCategory(categoryId);
    }


    // Mengubah Request DTO menjadi Model
    private Category convertToCategory(CreateCategoryRequestDTO request) {

        Category category = new Category();

        category.categoryName = request.categoryName;
        category.description = request.description;

        return category;
    }
}
