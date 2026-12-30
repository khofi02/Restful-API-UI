package com.bookstore.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import jakarta.ws.rs.Produces;

import java.nio.file.Files;
import java.nio.file.Paths;

@Path("/uploads/books")
public class BookCoverResource {

    private static final java.nio.file.Path UPLOAD_DIRECTORY =
            Paths.get("/uploads/books");

    @GET
    @Path("/{fileName}")
    @Produces({"image/jpeg", "image/png", "image/webp"})
    public Response getCover(@PathParam("fileName") String fileName) {

        if (fileName == null ||
                !fileName.matches("[0-9a-fA-F-]{36}\\.(jpg|png|webp)")) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        java.nio.file.Path filePath = UPLOAD_DIRECTORY.resolve(fileName);

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        String contentType = switch (fileName.substring(fileName.lastIndexOf(".") + 1)) {
            case "jpg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };

        StreamingOutput stream = output -> Files.copy(filePath, output);

        return Response.ok(stream)
                .type(contentType)
                .header("Content-Disposition", "inline")
                .header("X-Content-Type-Options", "nosniff")
                .build();
    }
}
