package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private AuthService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new AuthService();
    }

    // ---------- login ----------
    @Test
    @DisplayName("Login admin hop le")
    void loginValid() {
        User u = service.login("admin", "Admin@123");
        assertEquals("admin", u.getUsername());
        assertEquals("ADMIN", u.getRole());
    }

    @Test
    @DisplayName("Login sai mat khau")
    void loginWrongPassword() {
        assertThrows(IllegalArgumentException.class, () -> service.login("admin", "wrong"));
    }

    @Test
    @DisplayName("Mat khau phan biet hoa/thuong")
    void loginPasswordCaseSensitive() {
        assertThrows(IllegalArgumentException.class, () -> service.login("admin", "admin@123"));
    }

    @Test
    @DisplayName("Tai khoan khong ton tai")
    void loginUnknownUser() {
        assertThrows(IllegalArgumentException.class, () -> service.login("nobody", "Abc12345"));
    }

    @Test
    @DisplayName("Tai khoan bi khoa -> IllegalStateException")
    void loginLockedUser() {
        assertThrows(IllegalStateException.class, () -> service.login("lockeduser", "Lock@123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Username rong/null")
    void loginBlankUsername(String username) {
        assertThrows(IllegalArgumentException.class, () -> service.login(username, "Admin@123"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Password rong/null")
    void loginBlankPassword(String password) {
        assertThrows(IllegalArgumentException.class, () -> service.login("admin", password));
    }

    // ---------- register ----------
    @Test
    @DisplayName("Dang ky hop le -> role USER, active")
    void registerValid() {
        User u = service.register("newuser", "new@fpt.edu.vn", "Abc123", "Abc123");
        assertEquals("USER", u.getRole());
        assertTrue(u.isActive());
        assertTrue(u.getId() > 0);
    }

    @ParameterizedTest(name = "username={0} hop le={1}")
    @CsvSource({"abc,false", "abcd,true", "aaaaaaaaaaaaaaaaaaaa,true", "aaaaaaaaaaaaaaaaaaaaa,false",
            "ab_12,true", "ab-12,false", "ab 12,false"})
    @DisplayName("Bien/phan vung username")
    void registerUsernameBoundary(String username, boolean ok) {
        if (ok) {
            assertDoesNotThrow(() -> service.register(username, "u@fpt.edu.vn", "Abc123", "Abc123"));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> service.register(username, "u@fpt.edu.vn", "Abc123", "Abc123"));
        }
    }

    @Test
    @DisplayName("Username trung (khong phan biet hoa/thuong)")
    void registerDuplicateUsername() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("ADMIN", "other@fpt.edu.vn", "Abc123", "Abc123"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "abc@", "abc@fpt", "@fpt.edu.vn", "a b@fpt.edu.vn", ""})
    @DisplayName("Email sai dinh dang")
    void registerInvalidEmail(String email) {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("newuser", email, "Abc123", "Abc123"));
    }

    @Test
    @DisplayName("Email trung (khong phan biet hoa/thuong)")
    void registerDuplicateEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("newuser", "ADMIN@minishop.vn", "Abc123", "Abc123"));
    }

    @ParameterizedTest(name = "password={0} hop le={1}")
    @CsvSource({"Abc12,false", "Abc123,true", "Abcdefghijklmnopqr12,true", "Abcdefghijklmnopqrs12,false",
            "abc123,false", "Abcdef,false"})
    @DisplayName("Bien/phan vung password")
    void registerPasswordBoundary(String password, boolean ok) {
        assertEquals(ok, service.isValidPassword(password));
        if (ok) {
            assertDoesNotThrow(() -> service.register("newuser", "new@fpt.edu.vn", password, password));
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> service.register("newuser", "new@fpt.edu.vn", password, password));
        }
    }

    @Test
    @DisplayName("Xac nhan mat khau khong khop")
    void registerConfirmMismatch() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("newuser", "new@fpt.edu.vn", "Abc123", "Abc124"));
    }

    @Test
    @DisplayName("Password null khong hop le")
    void passwordNull() {
        assertFalse(service.isValidPassword(null));
    }

    @Test
    @DisplayName("Dang ky xong co the login")
    void registerThenLogin() {
        service.register("newuser", "new@fpt.edu.vn", "Abc123", "Abc123");
        assertEquals("newuser", service.login("newuser", "Abc123").getUsername());
    }
}
