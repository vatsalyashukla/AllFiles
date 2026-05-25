package com.epam.campus;

public class DemonstratingImmutability {
    private String string1;
    private String string2;
    private int newHashCodeString1;
    private int currentHashCodeString1;

    //parameterized constructor
    /**
     * Demonstrates the immutability of the String class.
     * Performs concatenation and verifies that a new String
     * object is created by comparing identity hash codes.
     *
     * @param string1 the original String entered by the user
     */
    public DemonstratingImmutability(String string1, String string2) {
        setString1(string1);
        setString2(string2);
        currentHashCodeString1 = System.identityHashCode(string1);
    }

    //getters and setters
    public String getString1() {
        return string1;
    }

    public void setString1(String string1) {
        this.string1 = string1;
    }

    public String getString2() {
        return string2;
    }

    public void setString2(String string2) {
        this.string2 = string2;
    }

    public int getCurrentHashCodeString1() {
        return currentHashCodeString1;
    }

    public int getNewHashCodeString1() {
        return System.identityHashCode(string1);
    }

    //method to concat strings

    public String concatStrings() {
        string1+=string2;
        return string1;
    }




}
