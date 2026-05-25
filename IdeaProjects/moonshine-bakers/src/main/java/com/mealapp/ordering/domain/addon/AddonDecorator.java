package com.mealapp.ordering.domain.addon;

import com.mealapp.ordering.domain.meal.Meal;

public abstract class AddonDecorator implements Meal {

    protected final Meal meal;

    protected AddonDecorator(Meal meal) {
        this.meal = meal;
    }
}
