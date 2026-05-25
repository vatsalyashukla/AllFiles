package com.epam.campus;

/**
 * Hello world!
 */
/**
 * Entry point of the application.
 * <p>
 * This class demonstrates:
 * <ul>
 *   <li>Reversing a sentence using {@link StringBuilder}</li>
 *   <li>Generating and printing a formatted address</li>
 * </ul>
 */
public class App {
    /**
     * Main method that executes the application logic.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("Hello World!");

        //Demonstration of reversing a string using stringBuilder
        String str = "mape krow ni I";

        StringReverser string = new StringReverser(str);

        System.out.println(string.getReversedSentence());

        //we can see the sentence has been reversed using stringBuilder

        //Demonstration of generating formatted address

        AddressGenerator addressGenerator = new AddressGenerator("104", "Hyderabad", "Telangana", "500081");

        addressGenerator.generateAddress();


    }
}
