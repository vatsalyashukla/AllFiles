package com.epam.campus;

import com.epam.campus.application.DatabaseConnectionPool;

import java.sql.*;

/**
 * This is the entry point of the application and is used for demonstrating the working of the application
 */
public class EntryPoint {
    public static void main(String[] args) {


        DatabaseConnectionPool pool1 =
                DatabaseConnectionPool.getInstance();

        DatabaseConnectionPool pool2 =
                DatabaseConnectionPool.getInstance();

        System.out.println(pool1);
        System.out.println(pool2);

        System.out.println(pool1 == pool2);
        System.out.println("we can see we got same hashcode and even equals method is also returning true");
try{
       Connection c= pool1.getConnection();
        Connection c1 =pool2.getConnection();
        c.close();
        c1.close();
}catch(Exception e){
    System.err.println(e.getMessage());
}
finally {
    pool2.shutdown();
    pool1.shutdown();
}
    }
}
