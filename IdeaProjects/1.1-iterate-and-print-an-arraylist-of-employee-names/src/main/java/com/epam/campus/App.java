package com.epam.campus;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates:
 * <ul>
 *   <li>Creating a fixed-size list using {@link Arrays#asList(Object[])}</li>
 *   <li>Iterating over a list using {@link Iterator}</li>
 *   <li>Iterating over a list using an enhanced for-loop</li>
 *   <li>Validating list elements before processing</li>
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
         * Create a fixed-size list of employee names.
         *
         * Note:
         * The list returned by Arrays.asList() does not support
         * add or remove operations.
         */
        List<String> employees = Arrays.asList(
                "Rajiv Sharma",
                "Anita Verma",
                "Amit Kumar",
                "Priya Singh",
                "Rohit Mehta",
                "Neha Gupta",
                "Suresh Iyer",
                "Kavita Nair",
                "Vikram Patel",
                "Pooja Malhotra"
        );

        /*
         * -------- Iteration using Iterator --------
         */
        Iterator<String> iterator = employees.iterator();
        while (iterator.hasNext()) {

            // Retrieve the next employee name only ONCE per iteration
            String employee = iterator.next();

            // Validate employee name
            if (employee == null || employee.trim().isEmpty()) {
                throw new IllegalArgumentException("Employee name is empty or null");
            }

            // Print employee name
            System.out.println(employee);
        }

        /*
         * -------- Iteration using enhanced for-loop --------
         */
        for (String employee : employees) {

            // Validate employee name
            if (employee == null || employee.trim().isEmpty()) {
                throw new IllegalArgumentException("Employee name is empty or null");
            }

            // Print employee names
            System.out.println(employee);
        }
    }
}
