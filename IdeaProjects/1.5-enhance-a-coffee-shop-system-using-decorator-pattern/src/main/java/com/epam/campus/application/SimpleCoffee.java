package com.epam.campus.application;

public class SimpleCoffee implements Coffee {
    private String description = "Simple Coffee";
    private double price = 10.0;

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public double getCost() {
        return price;
    }
}
