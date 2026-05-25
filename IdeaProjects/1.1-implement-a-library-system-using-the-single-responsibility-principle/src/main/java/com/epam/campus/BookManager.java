package com.epam.campus;

import java.util.List;

/**
 * Defines the contract for book-related operations.
 * <p>
 * Any class implementing this interface must provide
 * implementations for managing books.
 */
public interface BookManager {

    void getAllBooks();

    void addMultipleBooks(List<Book> newBooks);

    void issueBook(Book book, User user);

    void addBook(Book book);

    void removeBook(Book book);

    void submitBook(Book book, User user);

    void removeAllBooks();

    Book getBookByCode(String bookCode);

    void getAllBooksByAuthor(String author);

    void getBookByName(String bookName);
}
