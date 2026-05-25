package com.mealapp.ordering.implementation.pricing;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.pricing.Coupon;
import com.mealapp.ordering.domain.pricing.PricingStrategy;

public class DiscountedPricingStrategy implements PricingStrategy {
    private Coupon coupon;
    public DiscountedPricingStrategy(Coupon coupon) {
        this.coupon = coupon;
    }
    @Override
    public double calculatePrice(Meal meal){
        if (!coupon.isActive())
            throw new IllegalArgumentException("coupon is not active");
        double nonDiscountedPrice=meal.getPrice();
        double discountPercentage=coupon.getDiscountPercentage();
        return nonDiscountedPrice-(nonDiscountedPrice*discountPercentage)/100;
    }
}
