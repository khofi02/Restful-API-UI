package com.bookstore.service;
import com.bookstore.dto.BookResponseDTO;
import com.bookstore.dto.CreateBookRequestDTO;
import java.util.List;
import com.bookstore.dto.UpdateStockRequestDTO;

public interface BookService {
    List<BookResponseDTO> getAllBooks();
    void insertBook(CreateBookRequestDTO request);
    boolean updateBook(Integer bookId, CreateBookRequestDTO request);
    boolean deleteBook(Integer bookId);
    Integer getStockByBookId(Integer bookId);
    boolean updateStock(Integer bookId, UpdateStockRequestDTO request);
}