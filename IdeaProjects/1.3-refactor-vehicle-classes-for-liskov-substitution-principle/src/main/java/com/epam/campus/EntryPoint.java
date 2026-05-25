package com.epam.campus;

import com.epam.campus.application.Car;
import com.epam.campus.application.ElectricCar;
import com.epam.campus.application.Vehicle;

/**
 * This class contains main method and is the entry point of the application and this
 * also demonstrates the working of the application
 */

public class EntryPoint {
    public static void main(String[] args) {
        System.out.println("---Creating Car Object---");
        Vehicle car = new Car();
        car.startEngine();
        car.stopEngine();


        System.out.println();


        System.out.println("---Creating Electric Car Object---");
        car = new ElectricCar();
        car.startEngine();
        car.stopEngine();
        }
    }
