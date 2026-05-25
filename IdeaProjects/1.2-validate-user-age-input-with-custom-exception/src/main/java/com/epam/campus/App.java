package com.epam.campus;

import com.epam.campus.Exception.UnderAgeException;

import java.util.Scanner;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates:
 * <ul>
 *   <li>Reading user input from the console</li>
 *   <li>Validating input to ensure it is an integer</li>
 *   <li>Applying business rules on user age</li>
 *   <li>Throwing custom exceptions for invalid conditions</li>
 * </ul>
 * </p>
 */
public class App {

    /**
     * Main method that starts the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("Hello World!");

        /*
         * Using try-with-resources to ensure the Scanner
         * is automatically closed after use.
         */
        try (Scanner input = new Scanner(System.in)) {

            System.out.println("Please enter your age");

            /*
             * Validate that the user enters an integer.
             * The loop continues until a valid integer is provided.
             */
            while (!input.hasNextInt()) {
                System.out.println(
                        "Invalid input. Please enter again but recognized integer only."
                );
                input.next(); // Discard invalid (non-integer) input
            }

            int age = input.nextInt();

            /*
             * Validate age range.
             * Age must be within a reasonable range (0–100).
             */
            if (age < 0 || age > 100) {
                throw new IllegalArgumentException("Invalid age: age must be between 0 and 100.");
            }

            /*
             * Business rule:
             * If the user is under 18, throw a custom checked exception.
             */
            if (age < 18) {
                throw new UnderAgeException(
                        "The entered age is less than 18, which means the user is underage."
                );
            }

            // If all validations pass
            System.out.println("Age accepted. User is eligible.");

        } catch (UnderAgeException e) {
            // Handle business rule violation
            System.err.println("Underage error: " + e.getMessage());

        } catch (IllegalArgumentException e) {
            // Handle invalid age range
            System.err.println("Input validation error: " + e.getMessage());

        } catch (Exception e) {
            // Catch any unexpected exceptions
            System.err.println("Unexpected error occurred: " + e.getMessage());
        }
    }
}
