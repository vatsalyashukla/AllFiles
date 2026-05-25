package com.mealapp.ordering.implementation.addon;

import com.mealapp.ordering.domain.addon.AddonDecorator;
import com.mealapp.ordering.domain.meal.Meal;

public class VeggiesDecorator extends AddonDecorator {
    public VeggiesDecorator(Meal meal) {
        super(meal);
    }
    @Override
    public double getPrice() {
        return meal.getPrice()+50;
    }
    @Override
    public String getDescription() {
        return meal.getDescription()+ " with extra veggies";
    }
}
