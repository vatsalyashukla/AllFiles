package com.mealapp.ordering.implementation.vendor;
import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.meal.MealCategory;
import com.mealapp.ordering.domain.vendor.Vendor;
import com.mealapp.ordering.implementation.meal.Burger;
import com.mealapp.ordering.implementation.meal.Sandwich;
public class ThirdWaveCoffeeVendor implements Vendor{
    @Override
    public String getName() {
        return "Third Wave Coffee";
    }

    @Override
    public Meal createMeal(MealCategory category) {

        return switch (category) {
            case LUNCH, DINNER -> new Burger();
            case SNACKS -> new Sandwich();
            default -> throw new IllegalArgumentException(
                    "Third Wave Coffee does not serve " + category);
        };
    }
}
