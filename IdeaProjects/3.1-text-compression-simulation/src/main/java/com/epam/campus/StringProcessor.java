package com.epam.campus;

/**
 * StringProcessor is responsible for compressing a string by
 * replacing consecutive duplicate characters with the character
 * followed by its frequency.
 *
 * <p>
 * This implementation uses {@link StringBuilder} for efficient
 * string manipulation and follows Object-Oriented Programming principles
 * by encapsulating both data and behavior.
 * </p>
 *
 * @param string The input string to be processed.
 *               Must not be {@code null}.
 */
public record StringProcessor(String string) {

    /**
     * Constructs a StringProcessor with the specified input string.
     *
     * @param string the string to be compressed
     * @throws IllegalArgumentException if the input string is {@code null}
     */
    public StringProcessor {
        if (string == null) {
            throw new IllegalArgumentException("string is null");
        }
    }

    /**
     * Returns the input string.
     *
     * @return the string to be processed
     */
    @Override
    public String string() {
        return string;
    }


    /**
     * Compresses the string using run-length encoding and
     * prints the result to the console.
     *
     * <p>
     * Consecutive duplicate characters are replaced with
     * the character followed by the number of occurrences.
     * </p>
     *
     * <p>
     * Example:
     * <pre>
     * Input:  "aabbcc"
     * Output: "a2b2c2"
     * </pre>
     * </p>
     */
    public void process() {
        if (string.isEmpty()) {
            System.out.println("string is empty");
        }

        // StringBuilder is used for efficient string concatenation
        StringBuilder builder = new StringBuilder();

        // Iterate through the string characters
        for (int i = 0; i < string.length(); i++) {

            // Append the current character
            builder.append(string.charAt(i));

            int j = i + 1;   // Pointer to count consecutive duplicates
            int count = 1;   // At least one occurrence of current character

            // Count how many times the current character repeats consecutively
            while (j < string.length()
                    && string.charAt(j) == builder.charAt(builder.length() - 1)) {
                count++;
                j++;
            }

            // Append the frequency of the character
            builder.append(count);

            // Skip already counted characters
            i = j - 1;
        }

        // Print the compressed string
        System.out.println(builder);
    }
}
