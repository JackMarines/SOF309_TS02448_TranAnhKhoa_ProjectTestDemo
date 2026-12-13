package com.demo.selenium.tests;

import com.demo.selenium.pages.ProductPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductCrudSeleniumTest extends BaseSeleniumTest {
    private ProductPage page;

    @BeforeEach
    void loginFirst() {
        loginPage().open().login("admin", "Admin@123");
        page = new ProductPage(driver, BASE_URL);
        assertEquals("Xin chao, admin", page.welcomeText());
    }

    @Test
    @DisplayName("TC_SE_10 Them san pham hop le")
    void addProduct() {
        page.add("SP005", "Webcam Logitech C920", "1200000", "10", "Phu kien");
        assertEquals("Them san pham thanh cong!", page.successMessage());
        assertTrue(page.hasProductCode("SP005"));
        assertEquals(5, page.rowCount());
    }

    @Test
    @DisplayName("TC_SE_11 Them san pham ten qua ngan -> bao loi")
    void addProductInvalidName() {
        page.add("SP006", "ab", "1000", "1", "Phu kien");
        assertEquals("Ten san pham phai tu 3-100 ky tu", page.errorMessage());
        assertFalse(page.hasProductCode("SP006"));
    }

    @Test
    @DisplayName("TC_SE_12 Them san pham trung ma -> bao loi")
    void addProductDuplicateCode() {
        page.add("SP001", "San pham trung ma", "1000", "1", "Phu kien");
        assertTrue(page.errorMessage().contains("Ma san pham da ton tai"));
        assertEquals(4, page.rowCount());
    }

    @Test
    @DisplayName("TC_SE_13 Tim kiem theo tu khoa")
    void searchProduct() {
        page.search("keychron");
        assertEquals(1, page.rowCount());
        assertTrue(page.hasProductCode("SP001"));
    }

    @Test
    @DisplayName("TC_SE_14 Tim kiem khong co ket qua")
    void searchNoResult() {
        page.search("khong_ton_tai_xyz");
        assertEquals(0, page.rowCount());
    }

    @Test
    @DisplayName("TC_SE_15 Bam Sua -> form duoc dien san du lieu san pham")
    void editFormPrefilled() {
        page.clickEdit(1);
        assertEquals("SP001", page.codeFieldValue());
    }

    /** BUG DEV: hidden input ten "productId" nhung servlet doc "id" -> cap nhat bi hieu la them moi. */
    @Test
    @DisplayName("TC_SE_16 Cap nhat san pham")
    void updateProduct() {
        page.clickEdit(1);
        page.fillForm("SP001", "Ban phim co Keychron K2 V2", "1950000", "20", "Phu kien");
        page.save();
        assertFalse(page.hasErrorMessage(), "Cap nhat bi bao loi (bi hieu la them moi): " + (page.hasErrorMessage() ? page.errorMessage() : ""));
        assertEquals("Cap nhat san pham thanh cong!", page.successMessage());
        assertTrue(page.rowText("SP001").contains("Keychron K2 V2"));
        assertEquals(4, page.rowCount());
    }

    @Test
    @DisplayName("TC_SE_17 Xoa san pham")
    void deleteProduct() {
        page.clickDelete(4);
        assertEquals("Xoa san pham thanh cong!", page.successMessage());
        assertFalse(page.hasProductCode("SP004"));
        assertEquals(3, page.rowCount());
    }
}
