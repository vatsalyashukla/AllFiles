package com.epam.campus.application;

public class BikeFactory implements VehicleFactory{
    @Override
    public Bike createVehicle(String color,String model) {
        return new Bike(color,model);
    }
}
