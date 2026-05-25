package com.epam.campus;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class containing business logic related to books.
 * <p>
 * Implements BookManager interface.
 */
public class BookService implements BookManager {

    private BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        setBookRepository(bookRepository);
    }

    public void setBookRepository(BookRepository bookRepository) {
        if (bookRepository == null) {
            throw new NullPointerException("BookRepository cannot be null");
        }
        this.bookRepository = bookRepository;
    }

    @Override
    public void addBook(Book book) {
        if (book == null) {
            throw new NullPointerException("Book cannot be null");
        }
        bookRepository.addBook(book);
        System.out.println("Book added successfully");
    }

    @Override
    public void removeBook(Book book) {
        if (book == null) {
            throw new NullPointerException("Book cannot be null");
        }
        bookRepository.removeBook(book);
        System.out.println("Book removed successfully");
    }

    @Override
    public void removeAllBooks() {
        bookRepository.removeAllBooks();
        System.out.println("All books removed");
    }

    @Override
    public void getAllBooks() {
        bookRepository.getBooks().forEach(System.out::println);
    }

    @Override
    public void getAllBooksByAuthor(String author) {
        List<Book> result = bookRepository.getBooks()
                .stream()
                .filter(book -> book.getAuthor().equals(author))
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            System.out.println("No books found for author: " + author);
        } else {
            result.forEach(System.out::println);
        }
    }

    @Override
    public void getBookByName(String name) {
        List<Book> result = bookRepository.getBooks()
                .stream()
                .filter(book -> book.getTitle().equals(name))
                .collect(Collectors.toList());

        if (result.isEmpty()) {
            System.out.println("No books found with title: " + name);
        } else {
            result.forEach(System.out::println);
        }
    }

    @Override
    public void addMultipleBooks(List<Book> newBooks) {
        if (newBooks == null || newBooks.isEmpty()) {
            throw new IllegalArgumentException("Book list cannot be empty");
        }
        bookRepository.getBooks().addAll(newBooks);
        System.out.println("Multiple books added");
    }

    @Override
    public Book getBookByCode(String code) {
        return bookRepository.getBooks()
                .stream()
                .filter(book -> book.getBookCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void issueBook(Book book, User user) {
        removeBook(book);
        user.getIssuedBooks().add(book);
        System.out.println("Book issued to user");
    }

    @Override
    public void submitBook(Book book, User user) {
        user.getIssuedBooks().remove(book);
        addBook(book);
        System.out.println("Book submitted back to library");
    }
}
