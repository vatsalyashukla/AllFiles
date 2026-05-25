package com.epam.campus;

/**
 * Customer represents an entity with a name and a priority level.
 *
 * <p>
 * This class is used in conjunction with a {@link java.util.PriorityQueue}
 * to determine the order in which customers are processed.
 * </p>
 */
public class Customer {

    /**
     * Name of the customer.
     */
    private String name;

    /**
     * Priority level of the customer.
     * Higher values indicate higher priority.
     */
    private int priority;

    /**
     * Constructs a Customer with the specified name and priority.
     *
     * @param name     the customer's name
     * @param priority the customer's priority (0–100)
     */
    public Customer(String name, int priority) {
        setName(name);
        setPriority(priority);
    }

    /**
     * Returns the customer's name.
     *
     * @return customer name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the customer's name.
     *
     * @param name customer name
     * @throws IllegalArgumentException if the name is null or empty
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        this.name = name;
    }

    /**
     * Returns the customer's priority.
     *
     * @return priority value
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Sets the customer's priority.
     *
     * @param priority priority value (0–100)
     * @throws IllegalArgumentException if priority is outside valid range
     */
    public void setPriority(int priority) {
        if (priority < 0 || priority > 100) {
            throw new IllegalArgumentException(
                    "Customer priority must be between 0 and 100"
            );
        }
        this.priority = priority;
    }
}
