
package com.bookstore.service;

import com.bookstore.dto.BookResponseDTO;
import com.bookstore.dto.CreateBookRequestDTO;
import com.bookstore.dto.UpdateStockRequestDTO;
import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class BookServiceImpl implements BookService {

    @Inject
    BookRepository bookRepository;

    // Mengambil semua data buku
    @Override
    public List<BookResponseDTO> getAllBooks() {

        List<Book> books = bookRepository.getAllBooks();
        List<BookResponseDTO> result = new ArrayList<>();

        for (Book book : books) {
            BookResponseDTO dto = new BookResponseDTO();

            dto.bookId = book.bookId;
            dto.categoryId = book.categoryId;
            dto.title = book.title;
            dto.author = book.author;
            dto.description = book.description;
            dto.price = book.price;
            dto.stock = book.stock;
            dto.coverUrl = book.coverUrl;
            dto.createdAt = book.createdAt;
            dto.createdBy = book.createdBy;

            result.add(dto);
        }

        return result;
    }

    // Menambahkan buku
    @Override
    public void insertBook(CreateBookRequestDTO request) {

        validateBookRequest(request, null);

        Book book = convertToBook(request);

        book.title = request.title.trim();
        book.author = request.author.trim();

        book.createdAt = LocalDateTime.now();
        book.createdBy = null;

        bookRepository.insertBook(book);
    }

    // Mengubah buku
    @Override
    public boolean updateBook(Integer bookId, CreateBookRequestDTO request) {

        if (bookId == null || bookId <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid");
        }

        validateBookRequest(request, bookId);

        Book book = convertToBook(request);

        book.title = request.title.trim();
        book.author = request.author.trim();

        return bookRepository.updateBook(bookId, book);
    }

    // Menghapus buku
    @Override
    public boolean deleteBook(Integer bookId) {
        return bookRepository.deleteBook(bookId);
    }

    // Memvalidasi data buku sebelum disimpan atau diubah
    private void validateBookRequest(
            CreateBookRequestDTO request, Integer bookId) {

        if (request == null) {
            throw new IllegalArgumentException("Data buku wajib diisi");
        }

        if (request.title == null || request.title.isBlank()) {
            throw new IllegalArgumentException("Judul buku wajib diisi");
        }

        if (request.author == null || request.author.isBlank()) {
            throw new IllegalArgumentException("Nama penulis wajib diisi");
        }

        if (request.categoryId == null || request.categoryId <= 0) {
            throw new IllegalArgumentException("Kategori buku wajib dipilih");
        }

        if (!bookRepository.existsByCategoryId(request.categoryId)) {
            throw new IllegalArgumentException("Kategori tidak ditemukan");
        }

        if (request.price == null ||
                request.price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harga buku harus lebih dari 0");
        }

        if (request.stock == null || request.stock < 0) {
            throw new IllegalArgumentException("Stok buku tidak boleh negatif");
        }

        String title = request.title.trim();
        String author = request.author.trim();

        // Validasi duplikat saat menambahkan buku
        if (bookId == null) {

            if (bookRepository.existsByTitleAndAuthor(title, author)) {
                throw new IllegalArgumentException(
                        "Buku dengan judul dan penulis tersebut sudah tersedia"
                );
            }

        } else {

            // Validasi duplikat saat mengubah buku
            if (bookRepository.existsByTitleAndAuthorAndIdNot(
                    title, author, bookId)) {

                throw new IllegalArgumentException(
                        "Buku dengan judul dan penulis tersebut sudah tersedia"
                );
            }
        }
    }

    // Mengubah DTO menjadi Model
    private Book convertToBook(CreateBookRequestDTO request) {

        Book book = new Book();

        book.categoryId = request.categoryId;
        book.title = request.title;
        book.author = request.author;
        book.description = request.description;
        book.price = request.price;
        book.stock = request.stock;
        book.coverUrl = request.coverUrl;

        return book;
    }

    // Mengambil stok berdasarkan ID buku
    @Override
    public Integer getStockByBookId(Integer bookId) {
        return bookRepository.getStockByBookId(bookId);
    }

    // Mengubah stok buku
    @Override
    public boolean updateStock(Integer bookId, UpdateStockRequestDTO request) {

        if (bookId == null || bookId <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid");
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Data perubahan stok wajib diisi"
            );
        }

        if (request.quantity == null || request.quantity <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah stok harus lebih dari 0"
            );
        }

        Integer currentStock = bookRepository.getStockByBookId(bookId);

        if (currentStock == null) {
            return false;
        }

        int newStock;

        if ("IN".equalsIgnoreCase(request.type)) {

            try {
                newStock = Math.addExact(currentStock, request.quantity);
            } catch (ArithmeticException e) {
                throw new IllegalArgumentException(
                        "Jumlah stok terlalu besar"
                );
            }

        } else if ("OUT".equalsIgnoreCase(request.type)) {

            if (request.quantity > currentStock) {
                throw new IllegalArgumentException("Stok tidak mencukupi");
            }

            newStock = currentStock - request.quantity;

        } else {
            throw new IllegalArgumentException(
                    "Tipe perubahan harus IN atau OUT"
            );
        }

        return bookRepository.updateStock(bookId, newStock);
    }
}
