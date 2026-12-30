
package com.bookstore.resource;

import com.bookstore.dto.CategoryResponseDTO;
import com.bookstore.dto.CreateCategoryRequestDTO;
import com.bookstore.service.CategoryService;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    CategoryService categoryService;

    // GET: Mengambil semua kategori
    @GET
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryService.getAllCategories();
    }

    // POST: Menambahkan kategori
    @POST
    public Response insertCategory(CreateCategoryRequestDTO request) {

        try {
            categoryService.insertCategory(request);

            return Response.status(Response.Status.CREATED)
                    .entity(Map.of("message", "Kategori berhasil ditambahkan"))
                    .build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // PUT: Mengubah kategori
    @PUT
    @Path("/{id}")
    public Response updateCategory(
            @PathParam("id") Integer categoryId,
            CreateCategoryRequestDTO request) {

        try {
            boolean updated = categoryService.updateCategory(categoryId, request);

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Kategori tidak ditemukan"))
                        .build();
            }

            return Response.ok(
                    Map.of("message", "Kategori berhasil diperbarui")
            ).build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // DELETE: Menghapus kategori
    @DELETE
    @Path("/{id}")
    public Response deleteCategory(@PathParam("id") Integer categoryId) {

        try {
            boolean deleted = categoryService.deleteCategory(categoryId);

            if (!deleted) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("message", "Kategori tidak ditemukan"))
                        .build();
            }

            return Response.ok(
                    Map.of("message", "Kategori berhasil dihapus")
            ).build();

        } catch (IllegalArgumentException e) {
            return validationErrorResponse(e);
        }
    }

    // Mengubah error validasi menjadi HTTP response
    private Response validationErrorResponse(IllegalArgumentException e) {

        String message = e.getMessage();

        if (message != null &&
                (message.contains("sudah digunakan")
                        || message.contains("masih digunakan"))) {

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
