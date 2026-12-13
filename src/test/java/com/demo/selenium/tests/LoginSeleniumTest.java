package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_05 Dang nhap thanh cong -> /products, thay welcome-user")
    void loginSuccess() {
        loginPage().open().login("admin", "Admin@123");
        ProductPage products = new ProductPage(driver, BASE_URL);
        assertTrue(products.currentUrl().endsWith("/products"), products.currentUrl());
        assertEquals("Xin chao, admin", products.welcomeText());
    }

    @Test
    @DisplayName("TC_SE_06 Dang nhap sai mat khau -> bao loi")
    void loginWrongPassword() {
        LoginPage page = loginPage().open();
        page.login("admin", "SaiMatKhau1");
        assertEquals("Mat khau khong chinh xac", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_07 Dang nhap tai khoan bi khoa -> bao loi")
    void loginLockedUser() {
        LoginPage page = loginPage().open();
        page.login("lockeduser", "Lock@123");
        assertEquals("Tai khoan da bi khoa", page.errorMessage());
    }

    @Test
    @DisplayName("TC_SE_08 Dang nhap de trong -> bao loi")
    void loginEmpty() {
        LoginPage page = loginPage().open();
        page.login("", "");
        assertTrue(page.errorMessage().contains("khong duoc de trong"));
    }

    @Test
    @DisplayName("TC_SE_09 Truy cap /products khi chua dang nhap -> ve /login")
    void productsRequiresLogin() {
        new ProductPage(driver, BASE_URL).open();
        assertTrue(driver.getCurrentUrl().endsWith("/login"), driver.getCurrentUrl());
    }
}
