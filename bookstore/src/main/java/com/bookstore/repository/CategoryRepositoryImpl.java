
package com.bookstore.repository;

import com.bookstore.model.Category;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CategoryRepositoryImpl implements CategoryRepository {

    @Inject
    DataSource dataSource;

    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute(Connection connection) throws SQLException;
    }

    private <T> T executeWithConnection(SqlOperation<T> operation) {
        try (Connection connection = dataSource.getConnection()) {
            return operation.execute(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Operasi database kategori gagal", e);
        }
    }

    @Override
    public List<Category> getAllCategories() {
        String sql = """
                SELECT
                    category_id,
                    category_name,
                    description,
                    created_at,
                    created_by
                FROM categories
                ORDER BY category_id
                """;

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {

                List<Category> categories = new ArrayList<>();

                while (resultSet.next()) {
                    Category category = new Category();

                    category.categoryId = resultSet.getInt("category_id");
                    category.categoryName = resultSet.getString("category_name");
                    category.description = resultSet.getString("description");
                    category.createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                    int createdBy = resultSet.getInt("created_by");
                    category.createdBy = resultSet.wasNull() ? null : createdBy;

                    categories.add(category);
                }

                return categories;
            }
        });
    }

    @Override
    public void insertCategory(Category category) {
        String sql = """
                INSERT INTO categories
                    (category_name, description, created_at, created_by)
                VALUES (?, ?, ?, ?)
                """;

        executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, category.categoryName);
                statement.setString(2, category.description);
                statement.setTimestamp(3, Timestamp.valueOf(category.createdAt));

                if (category.createdBy != null) {
                    statement.setInt(4, category.createdBy);
                } else {
                    statement.setNull(4, Types.INTEGER);
                }

                statement.executeUpdate();
                return null;
            }
        });
    }

    @Override
    public boolean updateCategory(Integer categoryId, Category category) {
        String sql = """
                UPDATE categories
                SET category_name = ?, description = ?
                WHERE category_id = ?
                """;

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, category.categoryName);
                statement.setString(2, category.description);
                statement.setInt(3, categoryId);

                return statement.executeUpdate() > 0;
            }
        });
    }

    @Override
    public boolean deleteCategory(Integer categoryId) {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, categoryId);

                return statement.executeUpdate() > 0;
            }
        });
    }

    @Override
    public boolean existsByCategoryName(String categoryName) {
        String sql = """
                SELECT COUNT(*)
                FROM categories
                WHERE LOWER(category_name) = LOWER(?)
                """;

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, categoryName);

                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        });
    }

    @Override
    public boolean existsByCategoryNameAndIdNot(
            String categoryName, Integer categoryId) {

        String sql = """
                SELECT COUNT(*)
                FROM categories
                WHERE LOWER(category_name) = LOWER(?)
                  AND category_id <> ?
                """;

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, categoryName);
                statement.setInt(2, categoryId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        });
    }

    @Override
    public boolean existsBookByCategoryId(Integer categoryId) {
        String sql = """
                SELECT COUNT(*)
                FROM books
                WHERE category_id = ?
                """;

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, categoryId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        });
    }
}
