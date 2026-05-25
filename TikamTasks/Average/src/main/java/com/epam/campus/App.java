package com.epam.campus;
import java.util.stream.Collectors;

import java.util.*;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
	List<Student> studentList = new ArrayList<>();
studentList.add(new Student(1, "Alice", 20, "Female", "Computer Science", 2020, 88.5));
studentList.add(new Student(2, "Bob", 22, "Male", "Mechanical", 2019, 72.0));
studentList.add(new Student(3, "Alice", 21, "Male", "Electrical", 2021, 65.3));
studentList.add(new Student(4, "Diana", 23, "Female", "Computer Science", 2018, 91.2));
studentList.add(new Student(5, "Any", 19, "Female", "Civil", 2022, 76.4));
studentList.add(new Student(6, "Alice", 24, "Male", "Mechanical", 2017, 82.0));
studentList.add(new Student(7, "George", 20, "Male", "Computer Science", 2020, 89.7));
studentList.add(new Student(8, "Any", 21, "Female", "Electrical", 2021, 68.0));

Map<String,Double>map=studentList.stream().collect(Collectors.groupingBy(Student::getGender,Collectors.averagingDouble(Student::getMarks)));
System.out.println("male average marks :"+map.get("Male"));
System.out.println("female average marks :"+map.get("Female"));
 
    }
}
