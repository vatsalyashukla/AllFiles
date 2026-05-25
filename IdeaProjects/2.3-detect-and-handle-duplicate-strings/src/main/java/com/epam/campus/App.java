package com.epam.campus;

import java.util.Arrays;
import java.util.List;

/**
 * Application entry point.
 * <p>
 * Demonstrates the usage of {@link DetectDuplicateStrings} by
 * creating a sample list of strings and printing the detected duplicates.
 * </p>
 */
public class App {

    /**
     * Main method that executes the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("Hello World!");

        // Sample data containing duplicate strings
        List<String> list = Arrays.asList(
                "apple",
                "banana",
                "orange",
                "apple",
                "grape",
                "banana",
                "pear",
                "orange"
        );

        DetectDuplicateStrings detector =
                new DetectDuplicateStrings(list);

        System.out.println(detector.detectDuplicateStrings());
    }
}
