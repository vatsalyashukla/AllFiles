package com.mealapp.ordering.domain.payment;

import com.mealapp.ordering.domain.meal.Meal;

public interface PaymentStrategy {
    void pay(Meal meal);
}
