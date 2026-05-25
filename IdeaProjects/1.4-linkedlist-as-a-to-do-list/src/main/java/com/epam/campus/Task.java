package com.epam.campus;

/**
 * Task represents a unit of work with a deadline and status.
 *
 * <p>
 * Each task contains:
 * <ul>
 *   <li>A task name</li>
 *   <li>A deadline (in arbitrary units)</li>
 *   <li>A status indicating completion</li>
 * </ul>
 * </p>
 */
public class Task {

    /**
     * Name of the task.
     */
    private String name;

    /**
     * Deadline associated with the task.
     */
    private int deadLine;

    /**
     * Status of the task (e.g., "completed", "not completed").
     */
    private String status;

    /**
     * Constructs a Task with the specified name, deadline, and status.
     *
     * @param name     task name
     * @param deadLine deadline value
     * @param status   task status
     */
    public Task(String name, int deadLine, String status) {
        setName(name);
        setDeadLine(deadLine);
        setStatus(status);
    }

    /**
     * Returns the task status.
     *
     * @return task status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the task status.
     *
     * @param status task status
     */
    public void setStatus(String status) {
        if (!status.equalsIgnoreCase("completed") && !status.equalsIgnoreCase("not completed"))
            throw new IllegalArgumentException("Invalid status");
        this.status = status;
    }

    /**
     * Returns the task name.
     *
     * @return task name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the task name.
     *
     * @param name task name
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty");
        this.name = name;
    }

    /**
     * Returns the task deadline.
     *
     * @return deadline value
     */
    public int getDeadLine() {
        return deadLine;
    }

    /**
     * Sets the task deadline.
     *
     * @param deadLine deadline value
     */
    public void setDeadLine(int deadLine) {
        if (deadLine <= 0 || deadLine > 31)
            throw new IllegalArgumentException("Invalid dead line");
        this.deadLine = deadLine;
    }
}
