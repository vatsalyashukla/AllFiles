package com.epam.campus.application;

public class Rectangle implements Shape {
    private double length;
    private double breadth;

    public Rectangle(double length, double breadth) {
        setLength(length);
        setBreadth(breadth);
    }

    public void setLength(double length) {
        if(length < 0){
            throw new IllegalArgumentException("length cannot be less than 0");
        }
        this.length = length;
    }

    public void setBreadth(double breadth) {
        if(breadth < 0){
            throw new IllegalArgumentException("breadth cannot be less than 0");
        }
        this.breadth = breadth;
    }
    @Override
    public double calculateArea() {
        return length * breadth;
    }
}
