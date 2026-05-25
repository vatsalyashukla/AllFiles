package com.epam.campus;


import java.util.Scanner;

/**
 * Application entry point.
 *
 * <p>
 * Demonstrates usage of the {@link SafeDivide} class
 * and shows how division by zero is handled and logged
 * at the application boundary.
 * </p>
 */
public class App {


    /**
     * Main method to execute the program.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("Hello World!");

        // Demonstration of different division scenarios
        System.out.println("=== Safe Division Program ===");

        SafeDivide divider = new SafeDivide();


        try (Scanner scanner = new Scanner(System.in))
        {
            System.out.print("Enter numerator: ");
            if (!scanner.hasNextInt()) {
                throw new IllegalArgumentException("Numerator must be an integer.");
            }
            int num1 = scanner.nextInt();

            System.out.print("Enter denominator: ");
            if (!scanner.hasNextInt()) {
                throw new IllegalArgumentException("Denominator must be an integer.");
            }
            int num2 = scanner.nextInt();

            int result = divider.division(num1, num2);
            System.out.println("Result: " + result);

        } catch (IllegalArgumentException e) {
            System.err.println("Input error: " + e.getMessage());

        } catch (ArithmeticException e) {
            System.err.println("Calculation error: " + e.getMessage());

        } finally {
            System.out.println("Program execution completed.");
        }
    }
}
