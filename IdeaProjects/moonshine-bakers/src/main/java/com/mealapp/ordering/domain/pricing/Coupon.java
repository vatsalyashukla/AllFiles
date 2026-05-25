package com.mealapp.ordering.domain.pricing;

public class Coupon {

    private final String code;
    private final double discountPercentage;
    private final boolean active;

    public Coupon(String code, double discountPercentage, boolean active) {
        this.code = code;
        this.discountPercentage = discountPercentage;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public boolean isActive() {
        return active;
    }
}
