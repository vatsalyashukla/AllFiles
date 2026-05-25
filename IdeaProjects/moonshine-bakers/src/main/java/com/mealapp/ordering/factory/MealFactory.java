package com.mealapp.ordering.factory;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.meal.MealType;

public interface MealFactory {
    Meal createMeal(MealType type);
}
