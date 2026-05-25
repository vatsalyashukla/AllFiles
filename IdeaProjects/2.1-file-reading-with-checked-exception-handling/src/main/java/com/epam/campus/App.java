package com.epam.campus;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Application entry point.
 *
 * <p>
 * This program demonstrates how to read data from a text file
 * using {@link File} and {@link Scanner}, and how to handle
 * file-related exceptions.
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
        Scanner reader = new Scanner(System.in);
        /*
         * Attempt to read data from a file.
         * The file is expected to be present in the project directory.
         */
        try {
            File file = new File(Path.of("myfile.text"));

            // Scanner is used to read the contents of the file
             reader = new Scanner(file);

            /*
             * Traverse the file line by line and print each line.
             */
            while (reader.hasNextLine()) {
                String data = reader.nextLine();
                System.out.println(data);
            }

            // Close the scanner after use
            reader.close();
        }

        /*
         * This exception is thrown if the file does not exist
         * or cannot be accessed.
         */
        catch (FileNotFoundException e) {
            System.err.println("The file could not be found.");
        }

        catch (Exception e) {
            System.err.println("An unexpected error has occurred.");
        }
        finally {
            reader.close();
        }
    }
}
