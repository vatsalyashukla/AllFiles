package com.mealapp.ordering.implementation.meal;

import com.mealapp.ordering.domain.meal.Meal;

public class Burger implements Meal {
    @Override
    public double getPrice() {
        return 1500;
    }
    @Override
    public String getDescription() {
        return "A freshly grilled burger layered " +
                "with a tender patty, crisp lettuce, " +
                "ripe tomatoes, melted cheese, and signature " +
                "sauces, all served in a soft toasted bun";
    }
}
