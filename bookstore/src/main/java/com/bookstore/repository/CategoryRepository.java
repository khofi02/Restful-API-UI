
package com.bookstore.repository;

import com.bookstore.model.Category;
import java.util.List;

public interface CategoryRepository {

    List<Category> getAllCategories();

    void insertCategory(Category category);

    boolean updateCategory(Integer categoryId, Category category);

    boolean deleteCategory(Integer categoryId);

    boolean existsByCategoryName(String categoryName);

    boolean existsByCategoryNameAndIdNot(String categoryName, Integer categoryId);

    boolean existsBookByCategoryId(Integer categoryId);
}
