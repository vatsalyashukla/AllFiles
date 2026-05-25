package com.epam.campus;

import java.util.ArrayList;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.Collectors;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates the usage of a {@link Spliterator}
 * to traverse and split a collection of product names.
 * </p>
 *
 * <p>
 * The {@code Spliterator} is used to divide the list into
 * two independent parts, which are then processed separately.
 * This concept forms the basis of parallel processing in Java Streams.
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
         * Create an immutable list of product names.
         * List.of() returns an unmodifiable list.
         */
        List<String> products = List.of(
                "Laptop",
                "Smartphone",
                "Wireless Earbuds",
                "Smart Watch",
                "Bluetooth Speaker",
                "Tablet",
                "Power Bank",
                "External Hard Drive",
                "USB Flash Drive",
                "Gaming Mouse"
        );

        /*
         * Obtain a Spliterator from the list.
         * This Spliterator can traverse and split the data.
         */
        Spliterator<String> spliterator = products.spliterator();

        /*
         * Split the original Spliterator into two parts.
         * The returned Spliterator (spliterator1) represents
         * one portion of the data, while the original Spliterator
         * retains the remaining portion.
         */
        Spliterator<String> spliterator1 = spliterator.trySplit();

        /*
         * Process the first split of product names.
         * forEachRemaining() iterates over all remaining elements
         * of spliterator1.
         */
        spliterator1.forEachRemaining(
                name -> System.out.println("product name (category1): " + name)
        );

        /*
         * Process the remaining elements from the original Spliterator.
         * These represent the second portion of the split data.
         */
        spliterator.forEachRemaining(
                name -> System.out.println("product name (category2): " + name)
        );



    }
}
