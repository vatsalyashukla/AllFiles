package com.epam.campus;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        // when the vehicle is Truck
        Vehicle vehicle =new Truck();
        vehicle.move();
        // when the vehicle is biked
        vehicle=new Bike();
        vehicle.move();
        // when the vehicle is car
        vehicle=new Car();
        vehicle.move();
        
        /*negative points
        Add more specific implementation details for each vehicle type
        Include proper documentation and comments
        Implement error handling mechanisms
        Consider adding more vehicle-specific attributes and behaviors
         */
    }
}
