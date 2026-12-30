package com.bookstore.repository;
import com.bookstore.model.Book;
import java.util.List;

public interface BookRepository {
    List<Book> getAllBooks();
    void insertBook(Book book);
    boolean updateBook(Integer bookId, Book book);
    boolean deleteBook(Integer bookId);
    Integer getStockByBookId(Integer bookId);
    boolean updateStock(Integer bookId, Integer newStock);
    boolean existsByCategoryId(Integer categoryId);
    boolean existsByTitleAndAuthor(
            String title, String author);
    boolean existsByTitleAndAuthorAndIdNot(
            String title, String author, Integer bookId);
}