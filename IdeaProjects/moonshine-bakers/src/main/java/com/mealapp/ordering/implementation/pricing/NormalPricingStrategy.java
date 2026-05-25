package com.mealapp.ordering.implementation.pricing;

import com.mealapp.ordering.domain.meal.Meal;
import com.mealapp.ordering.domain.pricing.PricingStrategy;

public class NormalPricingStrategy implements PricingStrategy {
   @Override
    public double calculatePrice(Meal meal){
       return meal.getPrice();
   }


}
