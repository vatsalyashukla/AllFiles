package com.epam.campus.application;

public class Triangle implements Shape {
    private double base;
    private double height;

    public Triangle(double base, double height) {
        setBase(base);
        setHeight(height);
    }

    public void setBase(double base) {
        if (base <= 0) {
            throw new IllegalArgumentException("Base must be > 0");
        }
        this.base = base;
    }

    public void setHeight(double height) {
        if (height <= 0) {
            throw new IllegalArgumentException("Height must be > 0");
        }
        this.height = height;
    }

    @Override
    public double calculateArea() {
        return base * height * 0.5;
    }
}
