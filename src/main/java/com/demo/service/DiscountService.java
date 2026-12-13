package com.demo.service;

/**
 * Nghiep vu tinh tien & giam gia (rat phu hop de sinh vien viet JUnit 5
 * theo ky thuat phan vung tuong duong & gia tri bien).
 */
public class DiscountService {
    private static final double MIN_ORDER_FOR_COUPON = 500_000;
    private static final double MAX_COUPON_DISCOUNT = 100_000;

    public double calculateFinalPrice(double unitPrice, int quantity, String couponCode) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Don gia phai lon hon 0");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("So luong mua phai lon hon 0");
        }

        double subtotal = unitPrice * quantity;

        // Giam gia theo so luong
        double bulkRate = 0.0;
        if (quantity >= 10) {
            bulkRate = 0.10;
        } else if (quantity >= 5) {
            bulkRate = 0.05;
        }

        double afterBulk = subtotal * (1.0 - bulkRate);

        // Ap ma giam gia neu co
        double couponDiscount = 0.0;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            String code = couponCode.trim().toUpperCase();
            if ("SALE10".equals(code)) {
                if (subtotal >= MIN_ORDER_FOR_COUPON) {
                    couponDiscount = Math.min(afterBulk * 0.10, MAX_COUPON_DISCOUNT);
                }
            } else if ("VIP50K".equals(code)) {
                if (subtotal >= MIN_ORDER_FOR_COUPON) {
                    couponDiscount = 50_000;
                }
            } else {
                throw new IllegalArgumentException("Ma giam gia khong hop le: " + couponCode);
            }
        }

        return Math.max(0, afterBulk - couponDiscount);
    }
}
