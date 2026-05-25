package com.mealapp.ordering.implementation.addon;

import com.mealapp.ordering.domain.addon.AddonDecorator;
import com.mealapp.ordering.domain.meal.Meal;

public class CheeseDecorator extends AddonDecorator {
    public CheeseDecorator(Meal meal) {
        super(meal);
    }
    @Override
    public String getDescription() {
         return meal.getDescription()+" with extra cheese";
    }
    @Override
    public double getPrice() {
        return meal.getPrice()+50;
    }

}
