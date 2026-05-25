package com.epam.campus;

import java.util.HashSet;
import java.util.Set;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates the use of a {@link HashSet}
 * to store a collection of city names.
 * </p>
 *
 * <p>
 * It highlights the key property of {@code HashSet}:
 * duplicate elements are not allowed. Any attempt to add
 * duplicate city names is automatically ignored.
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
         * Create a HashSet to store city names.
         * HashSet does not maintain insertion order.
         */
        Set<String> cities = new HashSet<>();

        /*
         * Add city names to the set.
         * Duplicate entries are intentionally added
         * to demonstrate that HashSet stores only unique values.
         */
        cities.add("Mumbai");
        cities.add("Delhi");
        cities.add("Bengaluru");
        cities.add("Chennai");
        cities.add("Kolkata");

        // Duplicate entries (these will be ignored by HashSet)
        cities.add("Delhi");
        cities.add("Mumbai");
        cities.add("Chennai");

        /*
         * Iterate over the HashSet and print each city name.
         * The output order is not guaranteed.
         */
        for (String city : cities) {
            if(city==null||city.trim().isEmpty()){
                throw new IllegalArgumentException("City is empty");
            }
            System.out.println(city);
        }
    }
}
