import java.util.*;

public class Student{

public int id;
public String name;
public int age;
public String gender;
public String branch;
public int passingYear;
public double score;

public Student(int id,String name,int age,String gender,String branch,int passingYear,double score){
this.id=id;
this.name= name;
this.gender=gender;
this.age=age;
this.branch=branch;
this.passingYear=passingYear;
this.score=score;
}
@Override
public String toString(){
return id+" "+name+" "+gender+" "+age+" "+branch+" ";

}}