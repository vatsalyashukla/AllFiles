package com.epam.campus;

/**
 * Utility class responsible for reversing a sentence
 * using the {@link StringBuilder} class.
 */
public class StringReverser {

    /**
     * Stores the sentence to be reversed using StringBuilder.
     */
    private StringBuilder sentence;

    /**
     * Constructs a StringReverser with the given sentence.
     *
     * @param sentence the sentence to be reversed
     */
    public StringReverser(String sentence) {
        setSentence(sentence);
    }

    /**
     * Returns the StringBuilder containing the sentence.
     *
     * @return the sentence as a StringBuilder
     */
    public StringBuilder getSentence() {
        return sentence;
    }

    /**
     * Sets the sentence to be reversed.
     *
     * @param sentence the input sentence
     */
    public void setSentence(String sentence) {
        this.sentence = new StringBuilder(sentence);
    }

    /**
     * Reverses the sentence and returns it as a String.
     * <p>
     * This method demonstrates the mutability of StringBuilder.
     *
     * @return the reversed sentence
     */
    public String getReversedSentence() {
        return String.valueOf(sentence.reverse());
    }
}
