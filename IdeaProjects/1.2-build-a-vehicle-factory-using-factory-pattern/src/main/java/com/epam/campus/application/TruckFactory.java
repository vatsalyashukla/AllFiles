package com.epam.campus.application;

public class TruckFactory implements VehicleFactory{
    @Override
    public Truck createVehicle(String color, String model) {
        return new Truck(color, model);
    }
}
