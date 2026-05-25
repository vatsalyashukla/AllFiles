package com.epam.campus;

/**
 * Entry point of the application.
 * <p>
 * This class demonstrates the usage of {@link StringProcessor}
 * by compressing multiple input strings using run-length encoding.
 * </p>
 *
 * <p>
 * Example:
 * <pre>
 * Input:  "aabbcc"
 * Output: "a2b2c2"
 * </pre>
 * </p>
 */
public class App {

    /**
     * Main method that executes the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        // Greeting message
        System.out.println("Hello World!");

        // Create StringProcessor instances with different test inputs
        StringProcessor stringProcessor  = new StringProcessor("aabbcc");
        StringProcessor stringProcessor1 = new StringProcessor("a");
        StringProcessor stringProcessor2 = new StringProcessor("abc");
        StringProcessor stringProcessor3 = new StringProcessor("aabcca");
        StringProcessor stringProcessor4 = new StringProcessor("aaaaaa");

        // Process and print compressed versions of the strings
        stringProcessor.process();   // Expected: a2b2c2
        stringProcessor1.process();  // Expected: a1
        stringProcessor2.process();  // Expected: a1b1c1
        stringProcessor3.process();  // Expected: a2b1c2a1
        stringProcessor4.process();  // Expected: a6
    }
}
