package com.bookstore.repository;

import com.bookstore.model.Book;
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
public class BookRepositoryImpl implements BookRepository {

    @Inject
    DataSource dataSource;

    // Aturan untuk menjalankan operasi menggunakan koneksi database
    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute(Connection connection) throws SQLException;
    }

    // Satu tempat untuk membuka dan menutup koneksi database
    private <T> T executeWithConnection(SqlOperation<T> operation) {
        try (Connection connection = dataSource.getConnection()) {
            return operation.execute(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Operasi database gagal", e);
        }
    }

    // Mengambil semua data buku
    @Override
    public List<Book> getAllBooks() {

        String sql = """
                SELECT
                    book_id,
                    category_id,
                    title,
                    author,
                    description,
                    price,
                    stock,
                    cover_url,
                    created_at,
                    created_by
                FROM books
                ORDER BY book_id
                """;

        return executeWithConnection(connection -> {

            List<Book> books = new ArrayList<>();

            try (
                    PreparedStatement statement = connection.prepareStatement(sql);
                    ResultSet resultSet = statement.executeQuery()
            ) {
                while (resultSet.next()) {

                    Book book = new Book();

                    book.bookId = resultSet.getInt("book_id");
                    book.categoryId = resultSet.getInt("category_id");
                    book.title = resultSet.getString("title");
                    book.author = resultSet.getString("author");
                    book.description = resultSet.getString("description");
                    book.price = resultSet.getBigDecimal("price");
                    book.stock = resultSet.getInt("stock");
                    book.coverUrl = resultSet.getString("cover_url");
                    book.createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                    int createdBy = resultSet.getInt("created_by");
                    book.createdBy = resultSet.wasNull() ? null : createdBy;

                    books.add(book);
                }
            }

            return books;
        });
    }

    // Menambahkan data buku
    @Override
    public void insertBook(Book book) {

        String sql = """
                INSERT INTO books
                    (category_id, title, author, description, price, stock,
                     cover_url, created_at, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        executeWithConnection(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, book.categoryId);
                statement.setString(2, book.title);
                statement.setString(3, book.author);
                statement.setString(4, book.description);
                statement.setBigDecimal(5, book.price);
                statement.setInt(6, book.stock);
                statement.setString(7, book.coverUrl);
                statement.setTimestamp(8, Timestamp.valueOf(book.createdAt));

                if (book.createdBy != null) {
                    statement.setInt(9, book.createdBy);
                } else {
                    statement.setNull(9, Types.INTEGER);
                }

                statement.executeUpdate();
                return null;
            }
        });
    }

    // Mengubah data buku berdasarkan ID
    @Override
    public boolean updateBook(Integer bookId, Book book) {

        String sql = """
                UPDATE books
                SET
                    category_id = ?,
                    title = ?,
                    author = ?,
                    description = ?,
                    price = ?,
                    stock = ?,
                    cover_url = ?
                WHERE book_id = ?
                """;

        return executeWithConnection(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, book.categoryId);
                statement.setString(2, book.title);
                statement.setString(3, book.author);
                statement.setString(4, book.description);
                statement.setBigDecimal(5, book.price);
                statement.setInt(6, book.stock);
                statement.setString(7, book.coverUrl);
                statement.setInt(8, bookId);

                int rowsUpdated = statement.executeUpdate();

                return rowsUpdated > 0;
            }
        });
    }

    // Menghapus data buku berdasarkan ID
    @Override
    public boolean deleteBook(Integer bookId) {

        String sql = "DELETE FROM books WHERE book_id = ?";

        return executeWithConnection(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, bookId);

                int rowsDeleted = statement.executeUpdate();

                return rowsDeleted > 0;
            }
        });
    }

    @Override
    public Integer getStockByBookId(Integer bookId) {
        String sql = "SELECT stock FROM books WHERE book_id = ?";

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, bookId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getInt("stock");
                    }

                    return null;
                }
            }
        });
    }

    @Override
    public boolean updateStock(Integer bookId, Integer newStock) {
        String sql = "UPDATE books SET stock = ? WHERE book_id = ?";

        return executeWithConnection(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, newStock);
                statement.setInt(2, bookId);

                return statement.executeUpdate() > 0;
            }
        });
    }

    // Mengecek apakah kategori tersedia
    @Override
    public boolean existsByCategoryId(Integer categoryId) {

        String sql = """
            SELECT COUNT(*)
            FROM categories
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

    // Mengecek apakah judul dan penulis sudah digunakan
    @Override
    public boolean existsByTitleAndAuthor(String title, String author) {

        String sql = """
            SELECT COUNT(*)
            FROM books
            WHERE LOWER(title) = LOWER(?)
              AND LOWER(author) = LOWER(?)
            """;

        return executeWithConnection(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, title);
                statement.setString(2, author);

                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        });
    }

    // Mengecek duplikat saat mengubah buku
    @Override
    public boolean existsByTitleAndAuthorAndIdNot(
            String title, String author, Integer bookId) {

        String sql = """
            SELECT COUNT(*)
            FROM books
            WHERE LOWER(title) = LOWER(?)
              AND LOWER(author) = LOWER(?)
              AND book_id <> ?
            """;

        return executeWithConnection(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, title);
                statement.setString(2, author);
                statement.setInt(3, bookId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    return resultSet.getInt(1) > 0;
                }
            }
        });
    }
}
