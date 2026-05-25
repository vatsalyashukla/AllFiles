package com.mealapp.ordering.implementation.payment;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.payment.PaymentStrategy;

import static com.mealapp.ordering.app.MealOrderingConsole.logger;

public class OnlinePayment implements PaymentStrategy {
    @Override
    public void pay(Meal meal) {
        logger.info("pay {} rupees using online payment", meal.getPrice());
    }
}
