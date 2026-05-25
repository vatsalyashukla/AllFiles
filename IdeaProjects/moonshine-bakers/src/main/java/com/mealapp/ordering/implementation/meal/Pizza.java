package com.mealapp.ordering.implementation.meal;

import com.mealapp.ordering.domain.meal.Meal;

public class Pizza implements Meal {
    @Override
    public String getDescription() {
        return "Freshly baked pizza with a golden crust," +
                " layered with tangy tomato sauce, " +
                "gooey mozzarella cheese, and a variety of " +
                "flavorful toppings. Perfectly balanced, cheesy, and irresistible.";
    }
    @Override
    public double getPrice() {
        return 1000;
    }
}
