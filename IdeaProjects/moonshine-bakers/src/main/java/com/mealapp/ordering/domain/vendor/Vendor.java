package com.mealapp.ordering.domain.vendor;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.meal.MealCategory;

public interface Vendor {

    String getName();

    Meal createMeal(MealCategory category);
}
