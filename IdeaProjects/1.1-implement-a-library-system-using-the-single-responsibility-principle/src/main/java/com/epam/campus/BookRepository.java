package com.epam.campus;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class responsible for storing books in memory.
 * <p>
 * This class performs only CRUD operations and does not
 * contain business logic.
 */
public class BookRepository {

    private List<Book> books;

    /**
     * Initializes an empty book repository.
     */
    public BookRepository() {
        this.books = new ArrayList<>();
    }

    /**
     * Returns the list of books.
     */
    public List<Book> getBooks() {
        if (books.isEmpty()) {
            System.err.println("Book repository is empty");
        }
        return books;
    }

    public void addBook(Book book) {
        books.add(book);
    }

    public void removeBook(Book book) {
        books.remove(book);
    }

    public void removeAllBooks() {
        books.clear();
    }
}
