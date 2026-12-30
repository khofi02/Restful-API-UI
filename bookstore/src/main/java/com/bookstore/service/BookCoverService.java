
package com.bookstore.service;

import jakarta.enterprise.context.ApplicationScoped;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class BookCoverService {

    private static final Path UPLOAD_DIRECTORY =
            Paths.get("/uploads/books");

    private static final long MAX_FILE_SIZE =
            5 * 1024 * 1024;

    private static final Map<String, String> ALLOWED_TYPES =
            Map.of(
                    "image/jpeg", ".jpg",
                    "image/png", ".png"
            );

    public String saveCover(
            Path temporaryFile,
            String contentType) throws IOException {

        if (temporaryFile == null || !Files.exists(temporaryFile)) {
            throw new IllegalArgumentException(
                    "File gambar tidak ditemukan"
            );
        }

        long fileSize = Files.size(temporaryFile);

        if (fileSize == 0 || fileSize > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Ukuran gambar harus antara 1 byte dan 5 MB"
            );
        }

        String extension = ALLOWED_TYPES.get(contentType);

        if (extension == null) {
            throw new IllegalArgumentException(
                    "Format gambar harus JPEG atau PNG"
            );
        }

        BufferedImage image = ImageIO.read(temporaryFile.toFile());

        if (image == null) {
            throw new IllegalArgumentException(
                    "File yang diunggah bukan gambar yang valid"
            );
        }

        String actualFormat = ImageIO.getImageReaders(
                ImageIO.createImageInputStream(
                        temporaryFile.toFile()
                )
        ).hasNext() ? contentType : null;

        if (actualFormat == null) {
            throw new IllegalArgumentException(
                    "Format gambar tidak valid"
            );
        }

        if (image.getWidth() > 10000 || image.getHeight() > 10000) {
            throw new IllegalArgumentException(
                    "Dimensi gambar terlalu besar"
            );
        }

        Files.createDirectories(UPLOAD_DIRECTORY);

        String fileName = UUID.randomUUID() + extension;

        Path destination = UPLOAD_DIRECTORY.resolve(fileName);

        Files.copy(temporaryFile, destination);

        return "/uploads/books/" + fileName;
    }
}
