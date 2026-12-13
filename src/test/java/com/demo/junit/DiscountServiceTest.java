package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscountServiceTest {
    private final DiscountService service = new DiscountService();

    @ParameterizedTest(name = "price={0}, qty={1} -> {2}")
    @CsvSource({
            "100000, 1, 100000",
            "100000, 4, 400000",
            "100000, 5, 475000",
            "100000, 9, 855000",
            "100000, 10, 900000",
            "100000, 20, 1800000"
    })
    @DisplayName("Giam gia theo so luong (BR-DISC-02)")
    void bulkDiscount(double price, int qty, double expected) {
        assertEquals(expected, service.calculateFinalPrice(price, qty, ""), 0.01);
    }

    @Test
    @DisplayName("Coupon null khong giam them")
    void nullCouponNoDiscount() {
        assertEquals(400000, service.calculateFinalPrice(100000, 4, null), 0.01);
    }

    @ParameterizedTest(name = "price={0}, qty={1} -> IllegalArgumentException")
    @CsvSource({"0, 1", "-1, 1", "100000, 0", "100000, -5"})
    @DisplayName("Dau vao khong hop le (BR-DISC-01)")
    void invalidInput(double price, int qty) {
        assertThrows(IllegalArgumentException.class, () -> service.calculateFinalPrice(price, qty, ""));
    }

    @Test
    @DisplayName("SALE10 afterBulk = 600000 -> giam 10% = 60000")
    void sale10Applied() {
        assertEquals(540000, service.calculateFinalPrice(200000, 3, "SALE10"), 0.01);
    }

    @Test
    @DisplayName("SALE10 giam toi da 100000")
    void sale10Capped() {
        assertEquals(1900000, service.calculateFinalPrice(2_000_000, 1, "SALE10"), 0.01);
    }

    @Test
    @DisplayName("SALE10 afterBulk = 500000 (bien) van duoc giam")
    void sale10AtThreshold() {
        assertEquals(450000, service.calculateFinalPrice(500000, 1, "SALE10"), 0.01);
    }

    @Test
    @DisplayName("SALE10 afterBulk < 500000 khong duoc giam")
    void sale10BelowThreshold() {
        assertEquals(400000, service.calculateFinalPrice(100000, 4, "SALE10"), 0.01);
    }

    @Test
    @DisplayName("VIP50K afterBulk = 600000 -> tru 50000")
    void vip50kApplied() {
        assertEquals(550000, service.calculateFinalPrice(600000, 1, "VIP50K"), 0.01);
    }

    @Test
    @DisplayName("VIP50K afterBulk = 500000 (bien) van duoc giam")
    void vip50kAtThreshold() {
        assertEquals(450000, service.calculateFinalPrice(500000, 1, "VIP50K"), 0.01);
    }

    @Test
    @DisplayName("VIP50K afterBulk < 500000 khong duoc giam")
    void vip50kBelowThreshold() {
        assertEquals(499999, service.calculateFinalPrice(499999, 1, "VIP50K"), 0.01);
    }

    @Test
    @DisplayName("BUG: subtotal=500000 nhung afterBulk=475000 -> SALE10 khong duoc ap (BR-DISC-03)")
    void sale10UsesAfterBulkNotSubtotal() {
        assertEquals(475000, service.calculateFinalPrice(100000, 5, "SALE10"), 0.01);
    }

    @Test
    @DisplayName("BUG: subtotal=500000 nhung afterBulk=475000 -> VIP50K khong duoc ap (BR-DISC-03)")
    void vip50kUsesAfterBulkNotSubtotal() {
        assertEquals(475000, service.calculateFinalPrice(100000, 5, "VIP50K"), 0.01);
    }

    @Test
    @DisplayName("Ma giam gia khong hop le -> IllegalArgumentException")
    void invalidCoupon() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.calculateFinalPrice(100000, 1, "ABC"));
        assertEquals("Ma giam gia khong hop le: ABC", ex.getMessage());
    }
}
