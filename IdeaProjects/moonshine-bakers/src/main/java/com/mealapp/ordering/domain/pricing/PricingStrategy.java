package com.mealapp.ordering.domain.pricing;

import com.mealapp.ordering.domain.meal.Meal;

public interface PricingStrategy {

    double calculatePrice(Meal meal);
}
