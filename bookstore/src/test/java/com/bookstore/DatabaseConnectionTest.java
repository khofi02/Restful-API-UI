package com.bookstore;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class DatabaseConnectionTest {

    @Inject
    DataSource dataSource;

    @Test
    void testDatabaseConnection() throws Exception {
        try (Connection connection = dataSource.getConnection()) {

            assertTrue(connection.isValid(5));

            System.out.println("Koneksi ke BookspaceDB berhasil!");
        }
    }
}