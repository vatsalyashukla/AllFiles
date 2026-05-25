package org.epam.com;


import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This is the class which is responsible for processing
 * string it has a method named processString which processes the string
 **/

public class StringProcessor {
    private String input;


    public StringProcessor(String input) {
        setInput(input);
    }


    public String getInput() {
        return input;
    }


    public void setInput(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input is null");
        }
        this.input = input;
    }

    public String processString() {
        return Stream.of(input).collect(Collectors.joining("", "<<", ">>"));
    }
}
