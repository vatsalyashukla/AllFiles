package com.mealapp.ordering.factory;

import com.mealapp.ordering.domain.pricing.Coupon;
import com.mealapp.ordering.domain.pricing.PricingStrategy;
import com.mealapp.ordering.implementation.pricing.DiscountedPricingStrategy;
import com.mealapp.ordering.implementation.pricing.NormalPricingStrategy;

public class PricingStrategyFactory {

    private PricingStrategyFactory() {}

    public static PricingStrategy createStrategy(Coupon coupon) {

        if (coupon != null && coupon.isActive()) {
            return new DiscountedPricingStrategy(coupon);
        }

        return new NormalPricingStrategy();
    }
}
