package com.epam.campus.application;

public class Bike implements Vehicle {
    private String color;
    private String model;

    public Bike(String color, String model) {
        setColor(color);
        setModel(model);
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("color of the bike is not provided");
        }
        this.color = color;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("model of the bike is not provided");
        }
        this.model = model;
    }
    @Override
    public void moveVehicle() {
        System.out.println(model+" bike is moving.");
    }
}
