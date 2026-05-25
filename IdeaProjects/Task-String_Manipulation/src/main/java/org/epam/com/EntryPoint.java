package org.epam.com;

import java.util.Scanner;

/**
 * This class acts as the entry point
 * of the application and is also responsible
 * for demonstrating the working of the application
 **/


public class EntryPoint {

    static void main() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter the String : ");

        String input = sc.nextLine();
        StringProcessor processor = new StringProcessor(input);

        String result = processor.processString();
        System.out.println("Processed string : " + result);

    }
}

