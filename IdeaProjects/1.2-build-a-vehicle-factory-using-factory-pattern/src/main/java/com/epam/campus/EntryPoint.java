package com.epam.campus;

import com.epam.campus.application.*;

/**
 * EntryPoint class is the entry point of the
 * application and this class is also responsible
 * for demonstrating the working of the application.
 */
public class EntryPoint {
    public static void main(String[] args) {



        VehicleFactory vehicleFactory= new CarFactory();
        Vehicle vehicle=vehicleFactory.createVehicle("Blue","WagonR");
        vehicle.moveVehicle();
        System.out.println();

        vehicleFactory=new BikeFactory();
        vehicle=vehicleFactory.createVehicle("Black","TVS Rider");
        vehicle.moveVehicle();
        System.out.println();

        vehicleFactory=new TruckFactory();
        vehicle=vehicleFactory.createVehicle("White","Volvo");
        vehicle.moveVehicle();


    }
}
