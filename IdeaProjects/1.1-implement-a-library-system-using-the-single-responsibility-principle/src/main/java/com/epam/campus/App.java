package com.epam.campus;

import java.util.ArrayList;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");

        BookRepository bookRepository = new BookRepository();
        UserRepository userRepository = new UserRepository(new ArrayList<>());

        BookService bookService = new BookService(bookRepository);
        UserService userService = new UserService(userRepository);

        Book b1 = new Book("Java Basics", "James Gosling", "B101");
        Book b2 = new Book("Effective Java", "Joshua Bloch", "B102");

        bookService.addBook(b1);
        bookService.addBook(b2);

        System.out.println("\nAll Books:");
        bookService.getAllBooks();

        User user = new User("Alice", "U001", new ArrayList<>());
        userService.addUser(user);

        System.out.println("\nIssuing a book...");
        bookService.issueBook(b1, user);

        System.out.println("\nBooks after issuing:");
        bookService.getAllBooks();

        System.out.println("\nSubmitting the book...");
        bookService.submitBook(b1, user);

        System.out.println("\nFinal book list:");
        bookService.getAllBooks();
    }
}
