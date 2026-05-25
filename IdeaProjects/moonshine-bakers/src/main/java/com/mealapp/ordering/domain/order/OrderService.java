package com.mealapp.ordering.domain.order;

public class OrderService {

    public double placeOrder(Order order) {
        return order.getPricingStrategy()
                .calculatePrice(order.getMeal());
    }
}
