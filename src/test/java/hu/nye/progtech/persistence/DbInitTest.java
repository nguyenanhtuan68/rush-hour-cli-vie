package hu.nye.progtech.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DbInitTest {

    @AfterEach
    void tearDown() {
        DbInit.stopWebServer();
    }

    @Test
    void testConstructorAndGetters() {
        assertNotNull(new DbInit());
        assertNotNull(DbInit.getJdbcUrl());
        assertFalse(DbInit.getJdbcUrl().isBlank());
        assertNotNull(DbInit.getUser());
        assertNotNull(DbInit.getPassword());
    }

    @Test
    void testInitDbAndStopWebServer() {
        assertDoesNotThrow(DbInit::stopWebServer);
        assertDoesNotThrow(DbInit::initDb);
        // Gọi lại lần 2 để phủ nhánh if (webServer == null) == false
        assertDoesNotThrow(DbInit::initDb);
        assertDoesNotThrow(DbInit::stopWebServer);
    }

    @Test
    void testInitDbWhenPort8082IsBusy() throws Exception {
        try (ServerSocket ignored = new ServerSocket(8082)) {
            assertDoesNotThrow(DbInit::initDb);
        }
    }
}