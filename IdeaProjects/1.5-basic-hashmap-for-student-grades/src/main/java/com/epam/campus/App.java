package com.epam.campus;

import java.util.HashMap;
import java.util.Map;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates the usage of a {@link HashMap}
 * to store and display a mapping between names and grades.
 * </p>
 *
 * <p>
 * Each name (key) is associated with an integer grade (value).
 * The program iterates through the map and prints the data
 * in a tabular format.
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
         * Create a HashMap to store student names as keys
         * and their corresponding grades as values.
         */
        Map<String, Integer> map = new HashMap<>();

        // Insert name–grade pairs into the map
        map.put("Ashish", 30);
        map.put("Anil", 40);
        map.put("Aman", 50);
        map.put("Ajay", 70);
        map.put("Arav", 20);
        map.put("Aditya", 80);

        // Print table header
        System.out.println("Names" + " -    " + "Grades");

        /*
         * Iterate through the map using entrySet()
         * to access both keys and values.
         */
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            System.out.println(
                    entry.getKey() + " -    " + entry.getValue()
            );
        }
        Integer a= 128;
        Integer b= 128;
        System.out.println(a==b);
    }
}
