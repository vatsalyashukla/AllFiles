package com.mealapp.ordering.domain.order;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.pricing.PricingStrategy;
import com.mealapp.ordering.domain.vendor.Vendor;

public class Order {

    private final Meal meal;
    private final Vendor vendor;
    private final PricingStrategy pricingStrategy;
    private final String customerNote;

    public Order(Meal meal,
                 Vendor vendor,
                 PricingStrategy pricingStrategy,
                 String customerNote) {
        this.meal = meal;
        this.vendor = vendor;
        this.pricingStrategy = pricingStrategy;
        this.customerNote = customerNote;
    }

    public Meal getMeal() {
        return meal;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public String getCustomerNote() {
        return customerNote;
    }
}
