package com.epam.campus;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
        //Demonstration person 1
       Person person = new Person("James","Bhopal",24);
       System.out.println(person.toString());

       //Demonstration person 2
       Person person1 = new Person("Jamies","Delhi",25);
       System.out.println(person1.toString());
       /*negative points:
        Could benefit from constructor implementation
        Demonstrates usage in main method
        No input validation in setters
        Null checks for name and address
        Age validation (negative values)
        Empty string validation

        new negative points:
        (-5) Could benefit from additional validation methods and documentation
        (-2) Could benefit from interface implementation for better extensibility
        -2) Could add upper bound validation for age and length checks for strings
        (-1) Could benefit from more detailed comments/documentation
        */
    }
}
