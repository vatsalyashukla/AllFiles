package com.epam.campus.Exception;

/**
 * UnderAgeException is a custom checked exception.
 *
 * <p>
 * It is thrown when a user's age is below the required
 * minimum age (18 years).
 * </p>
 *
 * <p>
 * This exception represents a business rule violation
 * rather than a system failure.
 * </p>
 */
public class UnderAgeException extends Exception {

    /**
     * Constructs a new UnderAgeException with a descriptive message.
     *
     * @param message detailed explanation of the exception
     */
    public UnderAgeException(String message) {
        super(message);
    }
}
