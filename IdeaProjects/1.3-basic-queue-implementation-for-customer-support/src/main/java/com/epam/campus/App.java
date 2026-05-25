package com.epam.campus;

import java.util.PriorityQueue;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates the use of a {@link PriorityQueue}
 * to process {@link Customer} objects based on their priority.
 * </p>
 *
 * <p>
 * Customers with a higher priority value are processed first.
 * A custom comparator is used to override the default ordering.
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
         * Create a PriorityQueue with a custom comparator.
         *
         * By default, PriorityQueue processes elements in ascending order.
         * The comparator below reverses the order so that customers
         * with higher priority values are processed first.
         */
        PriorityQueue<Customer> queue =
                new PriorityQueue<>(
                        (c1, c2) -> c2.getPriority() - c1.getPriority()
                );

        /*
         * Add customers to the priority queue.
         * Each customer has a name and a priority value.
         */
        queue.add(new Customer("Jack", 10));
        queue.add(new Customer("Peter", 20));
        queue.add(new Customer("Mary", 30));
        queue.add(new Customer("Jill", 40));
        queue.add(new Customer("Page", 50));
        queue.add(new Customer("Max", 70));
        queue.add(new Customer("Pete", 60));

        /*
         * Retrieve and process customers in order of priority.
         * The poll() method removes and returns the
         * highest-priority customer from the queue.
         */
        while (!queue.isEmpty()) {
            Customer customer = queue.poll();
            System.out.println(
                    customer.getName() + " - " + customer.getPriority()
            );
        }
    }
}
