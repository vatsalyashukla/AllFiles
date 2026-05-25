package com.mealapp.ordering.implementation.meal;

import com.mealapp.ordering.domain.meal.Meal;

public class Sandwich implements Meal {
    @Override
    public String getDescription() {
        return "A delicious sandwich layered with fresh vegetables," +
                " savory fillings, and creamy spreads, served between" +
                " soft, freshly baked bread.";
    }
    @Override
    public double getPrice() {
        return 600;
    }
}
