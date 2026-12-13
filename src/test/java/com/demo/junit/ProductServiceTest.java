package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private ProductService service;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        service = new ProductService();
    }

    // ---------- search ----------
    @Test
    @DisplayName("findAll tra 4 san pham mau")
    void findAll() {
        assertEquals(4, service.findAll().size());
    }

    @ParameterizedTest(name = "keyword={0} -> {1} ket qua")
    @CsvSource({"sp001,1", "keychron,1", "PHU KIEN,2", "man hinh,1", "xyz_khong_co,0", "SP,4"})
    @DisplayName("Tim kiem theo code/name/category, khong phan biet hoa/thuong")
    void search(String keyword, int expected) {
        assertEquals(expected, service.search(keyword).size());
    }

    @Test
    @DisplayName("Keyword rong/khoang trang tra ve toan bo")
    void searchBlank() {
        assertEquals(4, service.search("").size());
        assertEquals(4, service.search("   ").size());
    }

    @Test
    @DisplayName("Keyword null tra ve toan bo")
    void searchNull() {
        assertEquals(4, service.search(null).size());
    }

    // ---------- create ----------
    @Test
    @DisplayName("Them hop le, code duoc viet hoa")
    void createValid() {
        Product p = service.create("sp005", "Webcam Logitech", 1200000, 10, "Phu kien");
        assertEquals("SP005", p.getCode());
        assertEquals(5, service.findAll().size());
        assertTrue(p.getId() > 0);
    }

    @Test
    @DisplayName("Them trung ma (khac hoa/thuong)")
    void createDuplicateCode() {
        assertThrows(IllegalArgumentException.class, () -> service.create("sp001", "Ten hop le", 1000, 1, "Phu kien"));
    }

    @Test
    @DisplayName("Ma san pham rong")
    void createBlankCode() {
        assertThrows(IllegalArgumentException.class, () -> service.create("", "Ten hop le", 1000, 1, "Phu kien"));
        assertThrows(IllegalArgumentException.class, () -> service.create("  ", "Ten hop le", 1000, 1, "Phu kien"));
        assertThrows(IllegalArgumentException.class, () -> service.create(null, "Ten hop le", 1000, 1, "Phu kien"));
    }

    @ParameterizedTest(name = "name length={0} hop le={1}")
    @CsvSource({"2,false", "3,true", "100,true", "101,false"})
    @DisplayName("Bien do dai ten 3-100")
    void createNameBoundary(int len, boolean ok) {
        String name = "a".repeat(len);
        if (ok) {
            assertDoesNotThrow(() -> service.create("NEW1", name, 1000, 1, "Phu kien"));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.create("NEW1", name, 1000, 1, "Phu kien"));
        }
    }

    @ParameterizedTest(name = "price={0} hop le={1}")
    @CsvSource({"-1,false", "0,false", "1,true", "1000000000,true", "1000000001,false"})
    @DisplayName("Bien gia (0 < price <= 1 ty)")
    void createPriceBoundary(double price, boolean ok) {
        if (ok) {
            assertDoesNotThrow(() -> service.create("NEW1", "Ten hop le", price, 1, "Phu kien"));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.create("NEW1", "Ten hop le", price, 1, "Phu kien"));
        }
    }

    @ParameterizedTest(name = "quantity={0} hop le={1}")
    @CsvSource({"-1,false", "0,true", "10000,true", "10001,false"})
    @DisplayName("Bien so luong 0-10000")
    void createQuantityBoundary(int qty, boolean ok) {
        if (ok) {
            assertDoesNotThrow(() -> service.create("NEW1", "Ten hop le", 1000, qty, "Phu kien"));
        } else {
            assertThrows(IllegalArgumentException.class, () -> service.create("NEW1", "Ten hop le", 1000, qty, "Phu kien"));
        }
    }

    @Test
    @DisplayName("Danh muc rong")
    void createBlankCategory() {
        assertThrows(IllegalArgumentException.class, () -> service.create("NEW1", "Ten hop le", 1000, 1, "  "));
    }

    // ---------- update ----------
    @Test
    @DisplayName("Cap nhat giu nguyen ma cua chinh minh")
    void updateKeepOwnCode() {
        Product p = service.update(1, "SP001", "Ban phim moi", 999000, 3, "Phu kien");
        assertEquals("Ban phim moi", p.getName());
        assertEquals(999000, p.getPrice(), 0.01);
    }

    @Test
    @DisplayName("Cap nhat trung ma san pham khac")
    void updateDuplicateOtherCode() {
        assertThrows(IllegalArgumentException.class, () -> service.update(1, "SP002", "Ban phim moi", 1000, 1, "Phu kien"));
    }

    @Test
    @DisplayName("Cap nhat ID khong ton tai")
    void updateNotFound() {
        assertThrows(IllegalArgumentException.class, () -> service.update(999, "SP999", "Ten hop le", 1000, 1, "Phu kien"));
    }

    // ---------- delete ----------
    @Test
    @DisplayName("Xoa ID ton tai -> true")
    void deleteExisting() {
        assertTrue(service.delete(1));
        assertTrue(service.findById(1).isEmpty());
        assertEquals(3, service.findAll().size());
    }

    @Test
    @DisplayName("Xoa ID khong ton tai -> false")
    void deleteMissing() {
        assertFalse(service.delete(999));
    }
}
