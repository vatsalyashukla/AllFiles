package com.mealapp.ordering.factory;

import com.mealapp.ordering.domain.addon.AddonType;
import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.implementation.addon.CheeseDecorator;
import com.mealapp.ordering.implementation.addon.SpiceDecorator;
import com.mealapp.ordering.implementation.addon.VeggiesDecorator;

public class AddOnFactory {

    private AddOnFactory() {}

    public static Meal addAddon(Meal meal, AddonType type) {

        switch (type) {
            case CHEESE:
                return new CheeseDecorator(meal);
            case EXTRA_SPICY:
                return new SpiceDecorator(meal);

            case VEGGIES:
                return new VeggiesDecorator(meal);
            default:
                throw new IllegalArgumentException("Unsupported addon: " + type);
        }
    }
}
