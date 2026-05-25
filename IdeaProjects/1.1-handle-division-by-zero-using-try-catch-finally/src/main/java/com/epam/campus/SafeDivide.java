package com.epam.campus;

public class SafeDivide implements Division {
    public int division(int dividend, int divisor) {
        if (divisor == 0) {
            String message = String.format(
                    "Invalid division attempt: denominator is zero (dividend=%d, divisor=%d)",
                    dividend, divisor
            );
            throw new ArithmeticException(message);
        }
        if (dividend == Integer.MIN_VALUE && divisor == -1) {
            String message = String.format(
                    "Integer overflow detected for division (dividend=%d, divisor=%d)",
                    dividend, divisor
            );
            throw new ArithmeticException(message);
        }
        return dividend / divisor;
    }
}
