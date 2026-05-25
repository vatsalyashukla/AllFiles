package com.epam.campus;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates:
 * <ul>
 *   <li>Using a {@link LinkedList} to store {@link Task} objects</li>
 *   <li>Iterating through a collection of tasks</li>
 *   <li>Removing completed tasks while iterating</li>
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
         * Create a LinkedList to store Task objects.
         * LinkedList is suitable here because it allows
         * efficient removal of elements during iteration
         * when using an Iterator.
         */
        List<Task> tasks = new LinkedList<>();

        // Add tasks with different deadlines and statuses
        tasks.add(new Task("Task1", 11, "completed"));
        tasks.add(new Task("Task2", 12, "completed"));
        tasks.add(new Task("Task3", 30, "not completed"));
        tasks.add(new Task("Task4", 6, "not completed"));
        tasks.add(new Task("Task5", 7, "not completed"));


        Iterator<Task> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            Task task = iterator.next();

            // Remove completed tasks
            if ("completed".equals(task.getStatus())) {
                iterator.remove();
            } else {
                // Print the name of tasks that are not completed
                System.out.println(task.getName());
            }
        }
    }
}
