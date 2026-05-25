package com.mealapp.ordering.implementation.vendor;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.meal.MealCategory;
import com.mealapp.ordering.domain.vendor.Vendor;
import com.mealapp.ordering.implementation.meal.Sandwich;

public class StarbucksVendor implements Vendor {

    @Override
    public String getName() {
        return "Starbucks";
    }

    @Override
    public Meal createMeal(MealCategory category) {

        return switch (category) {
            case BREAKFAST, SNACKS -> new Sandwich();
            default -> throw new IllegalArgumentException(
                    "Starbucks does not serve " + category);
        };
    }
}
