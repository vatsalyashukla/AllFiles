package com.epam.campus;
/**
 * SplitName is a utility class that accepts a user's full name,
 * validates it, splits it into name components, prints the first and
 * last name in uppercase, and demonstrates String immutability.
 */
public class SplitName {
    private String name;
    public SplitName(String name) {
        setName(name);
    }
    //getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Invalid name. Use alphabetic characters and spaces only.");
        }
        this.name = name;
    }
    //Split methods
    /**
     * Splits the full name into individual name parts.
     * Handles multiple spaces by trimming the input and
     * splitting on one or more whitespace characters.
     *
     * @param name the validated full name
     * @return an array containing the name parts
     */
    public static String[] splitName(String name) {
        return name.trim().split("\\s+");
    }
    //print methods
    /**
     * Prints the first and last name in uppercase.
     * - If only one name is provided, last name is displayed as N/A
     * - If multiple names exist, the first and last elements are used
     *
     *
     */
    public  void printNameInUpperCase() {
        String[] nameParts = splitName(name);
        if (nameParts.length == 1) {
            System.out.println("First Name: " + nameParts[0].toUpperCase());
            System.out.println("Last Name : N/A");
        } else {
            System.out.println("First Name: " + nameParts[0].toUpperCase());
            System.out.println("Last Name : " +
                    nameParts[nameParts.length - 1].toUpperCase());
        }
    }
    //method to validate name
    /**
     * Validates the user input name.
     * A valid name:
     * - Is not null or empty
     * - Contains only alphabetic characters and spaces
     *
     * @param name the input full name
     * @return true if the name is valid, false otherwise
     */
    public boolean isValidName(String name) {
        return name != null && name.matches("[a-zA-Z ]+") && !name.trim().isEmpty();
    }


}
