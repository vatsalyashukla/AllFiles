package com.epam.campus;

import com.epam.campus.application.*;

/**
 * This class acts as the entry point of the application
 * and is also responsible for demonstrating the working
 * of the application
 */
public class CoffeeShop {
    public static void main(String[] args) {

        Coffee coffee = new SimpleCoffee();

        coffee = new MilkDecorator(coffee);
        coffee = new SugarDecorator(coffee);
        coffee = new WhippedCreamDecorator(coffee);

        System.out.println(coffee.getDescription());
        System.out.println("Total Cost: " + coffee.getCost());
    }
}
