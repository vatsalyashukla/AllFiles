package com.epam.campus;

import com.epam.campus.application.Circle;
import com.epam.campus.application.Rectangle;
import com.epam.campus.application.Shape;
import com.epam.campus.application.Triangle;

/**
 * This class is the entry point of the application it demonstrates the working of application
 */
public class EntryPoint {
    public static void main(String[] args) {
        Shape shape;

        System.out.print("Area of Circle : ");
        shape = new Circle(5);
        System.out.println(shape.calculateArea());

        System.out.print("Area of Rectangle : ");
        shape = new Rectangle(15, 5);
        System.out.println(shape.calculateArea());

        System.out.print("Area of Triangle : ");
        shape = new Triangle(8, 5);
        System.out.println(shape.calculateArea());

    }
}
