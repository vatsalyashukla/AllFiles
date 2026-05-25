package com.epam.campus.application;

public class CarFactory implements VehicleFactory {
    @Override
    public Car createVehicle(String color,String model) {
        return new Car(color,model);
    }
}
