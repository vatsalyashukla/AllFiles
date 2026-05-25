import java.util.*;

public class Main{

public static void main(String [] args){

List<Student> studentList = new ArrayList<>();
studentList.add(new Student(1, "Alice", 30, "Female", "Computer Science", 2020, 88.5));
studentList.add(new Student(2, "Bob", 22, "Male", "Mechanical", 2019, 72.0));
studentList.add(new Student(3, "Charlie", 21, "Male", "Electrical", 2021, 65.3));
studentList.add(new Student(4, "Diana", 23, "Female", "Computer Science", 2018, 91.2));
studentList.add(new Student(5, "Eva", 19, "Female", "Civil", 2022, 76.4));
studentList.add(new Student(6, "Frank", 26, "Male", "Mechanical", 2017, 82.0));
studentList.add(new Student(7, "George", 20, "Male", "Computer Science", 2020, 89.7));
studentList.add(new Student(8, "Hannah", 41, "Female", "Electrical", 2021, 68.0));

List<Student> above25=studentList.stream().filter(e->e.age>25).toList();
List<Student> below25=studentList.stream().filter(e->e.age<25).toList();

System.out.println(above25.toString());
System.out.println(below25.toString());
}}