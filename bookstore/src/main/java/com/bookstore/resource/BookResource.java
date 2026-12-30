package com.bookstore.resource;

import com.bookstore.dto.BookResponseDTO;
import com.bookstore.dto.CreateBookRequestDTO;
import com.bookstore.dto.UpdateStockRequestDTO;
import com.bookstore.service.BookService;
import com.bookstore.service.BookCoverService;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    BookService bookService;

    @Inject
    BookCoverService bookCoverService;

    // GET: Mengambil semua data buku
    @GET
    public List<BookResponseDTO> getAllBooks() {
        return bookService.getAllBooks();
    }

    // POST: Menambahkan buku menggunakan JSON
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response insertBook(CreateBookRequestDTO request) {

        try {
            bookService.insertBook(request);

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of("message", "Buku berhasil ditambahkan"))
                    .build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // POST: Menambahkan buku dengan upload cover
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response insertBookWithCover(
            @RestForm("categoryId") Integer categoryId,
            @RestForm("title") String title,
            @RestForm("author") String author,
            @RestForm("description") String description,
            @RestForm("price") BigDecimal price,
            @RestForm("stock") Integer stock,
            @RestForm("cover") FileUpload cover) {

        try {
            CreateBookRequestDTO request = new CreateBookRequestDTO();

            request.categoryId = categoryId;
            request.title = title;
            request.author = author;
            request.description = description;
            request.price = price;
            request.stock = stock;

            if (cover != null) {
                request.coverUrl = bookCoverService.saveCover(
                        cover.uploadedFile(),
                        cover.contentType()
                );
            }

            bookService.insertBook(request);

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of("message", "Buku berhasil ditambahkan"))
                    .build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        } catch (IOException e) {
            return Response.serverError()
                    .entity(Map.of("message", "Gagal menyimpan gambar"))
                    .build();
        }
    }

    // PUT: Mengubah buku menggunakan JSON
    @PUT
    @Path("/{bookId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateBook(
            @PathParam("bookId") Integer bookId,
            CreateBookRequestDTO request) {

        try {
            boolean updated = bookService.updateBook(bookId, request);

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Buku tidak ditemukan"))
                        .build();
            }

            return Response.ok(
                    Map.of("message", "Buku berhasil diperbarui")
            ).build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // PUT: Mengubah buku dengan upload cover
    @PUT
    @Path("/{bookId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response updateBookWithCover(
            @PathParam("bookId") Integer bookId,
            @RestForm("categoryId") Integer categoryId,
            @RestForm("title") String title,
            @RestForm("author") String author,
            @RestForm("description") String description,
            @RestForm("price") BigDecimal price,
            @RestForm("stock") Integer stock,
            @RestForm("cover") FileUpload cover) {

        try {
            BookResponseDTO existingBook = bookService.getAllBooks()
                    .stream()
                    .filter(book -> book.bookId.equals(bookId))
                    .findFirst()
                    .orElse(null);

            if (existingBook == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Buku tidak ditemukan"))
                        .build();
            }

            CreateBookRequestDTO request = new CreateBookRequestDTO();

            request.categoryId = categoryId;
            request.title = title;
            request.author = author;
            request.description = description;
            request.price = price;
            request.stock = stock;

            // Jika tidak memilih gambar baru, gunakan cover lama
            if (cover != null) {
                request.coverUrl = bookCoverService.saveCover(
                        cover.uploadedFile(),
                        cover.contentType()
                );
            } else {
                request.coverUrl = existingBook.coverUrl;
            }

            bookService.updateBook(bookId, request);

            return Response.ok(
                    Map.of("message", "Buku berhasil diperbarui")
            ).build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        } catch (IOException e) {
            return Response.serverError()
                    .entity(Map.of("message", "Gagal menyimpan gambar"))
                    .build();
        }
    }

    // DELETE: Menghapus buku
    @DELETE
    @Path("/{bookId}")
    public Response deleteBook(@PathParam("bookId") Integer bookId) {

        boolean deleted = bookService.deleteBook(bookId);

        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("message", "Buku tidak ditemukan"))
                    .build();
        }

        return Response.ok(
                Map.of("message", "Buku berhasil dihapus")
        ).build();
    }

    // GET: Mengambil stok buku
    @GET
    @Path("/{id}/stock")
    public Response getStockByBookId(@PathParam("id") Integer bookId) {

        Integer stock = bookService.getStockByBookId(bookId);

        if (stock == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("message", "Buku tidak ditemukan"))
                    .build();
        }

        return Response.ok(stock).build();
    }

    // PUT: Mengubah stok buku
    @PUT
    @Path("/{id}/stock")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateStock(
            @PathParam("id") Integer bookId,
            UpdateStockRequestDTO request) {

        try {
            boolean updated = bookService.updateStock(bookId, request);

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Buku tidak ditemukan"))
                        .build();
            }

            return Response.ok(
                    Map.of("message", "Stok buku berhasil diperbarui")
            ).build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // Mengubah error validasi menjadi HTTP response
    private Response validationErrorResponse(IllegalArgumentException e) {

        String message = e.getMessage();

        if (message != null && message.contains("sudah tersedia")) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("message", message))
                    .build();
        }

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", message == null
                        ? "Data tidak valid" : message))
                .build();
    }
}
