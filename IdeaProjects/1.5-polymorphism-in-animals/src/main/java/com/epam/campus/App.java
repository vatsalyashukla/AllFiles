package com.epam.campus;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        //Sound when the animal is unknown
        Animal animal = new Animal();
        animal.sound();
        //Sound when the animal is Cat
        animal=new Cat();
        animal.sound();
        //Sound when the animal is Dog
        animal=new Dog();
        animal.sound();

        //some basic negative feedback nothing prominent
    }
}
