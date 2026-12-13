package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01 Dang ky thanh cong -> /login?registered=true")
    void registerSuccess() {
        RegisterPage page = new RegisterPage(driver, BASE_URL).open();
        page.register("newuser01", "new01@fpt.edu.vn", "Abc123", "Abc123");
        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"), driver.getCurrentUrl());
        assertTrue(new LoginPage(driver, BASE_URL).successMessage().contains("Dang ky thanh cong"));
    }

    @Test
    @DisplayName("TC_SE_02 Dang ky username da ton tai -> bao loi")
    void registerDuplicateUsername() {
        RegisterPage page = new RegisterPage(driver, BASE_URL).open();
        page.register("admin", "other@fpt.edu.vn", "Abc123", "Abc123");
        assertEquals("Username da ton tai", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_03 Dang ky xac nhan mat khau khong khop -> bao loi")
    void registerPasswordMismatch() {
        RegisterPage page = new RegisterPage(driver, BASE_URL).open();
        page.register("newuser02", "new02@fpt.edu.vn", "Abc123", "Abc999");
        assertEquals("Xac nhan mat khau khong khop", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_04 Dang ky username qua ngan (3 ky tu) -> bao loi")
    void registerShortUsername() {
        RegisterPage page = new RegisterPage(driver, BASE_URL).open();
        page.register("abc", "abc@fpt.edu.vn", "Abc123", "Abc123");
        assertTrue(page.errorMessage().contains("Username phai tu 4-20 ky tu"));
    }
}
