package com.epam.campus;

/**
 * Hello world!
 */
/**
 * Entry point of the program.
 * Accepts user input and coordinates validation, processing,
 * and immutability demonstration.
 *
 *
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        //splitting names and print them after changing them to uppercase

        //1)Vatsalya Shukla
        SplitName splitName=new SplitName("Vatsalya Shukla");
        splitName.printNameInUpperCase();

        //2)Ram Gupta
        SplitName splitName1=new SplitName("Ram Gupta");
        splitName1.printNameInUpperCase();

        //Demonstrating that the strings are immutable in java

        DemonstratingImmutability demonstratingImmutability= new DemonstratingImmutability("Ram","Gupta");

        //In java almost every data can be uniquely identified with the help of hashcode
        //current hashcode of string1 which is "Ram"

        System.out.println(demonstratingImmutability.getCurrentHashCodeString1());

        //now lets concat string1 and string 2

        System.out.println(demonstratingImmutability.concatStrings());

        //new hashcode of string1 which is "RamGupta"

        System.out.println(demonstratingImmutability.getNewHashCodeString1());

        //as we can see in the output that both the hashcode are different
        // which means a new string is created after concatenation of string 2 to string1

    }
}
