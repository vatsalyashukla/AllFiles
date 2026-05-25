package com.epam.campus;

/**
 * Represents a Book entity in the library.
 * <p>
 * A book contains:
 * - title
 * - author
 * - unique bookCode
 * <p>
 * Validation is performed to ensure invalid data is not stored.
 */
public class Book {

    private String title;
    private String author;
    private String bookCode;

    /**
     * Constructs a Book with the given details.
     *
     * @param title    title of the book
     * @param author   author of the book
     * @param bookCode unique code of the book
     */
    public Book(String title, String author, String bookCode) {
        setTitle(title);
        setAuthor(author);
        setBookCode(bookCode);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Book title cannot be empty");
        }
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Book author cannot be empty");
        }
        this.author = author;
    }

    public String getBookCode() {
        return bookCode;
    }

    public void setBookCode(String bookCode) {
        if (bookCode == null || bookCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Book code cannot be empty");
        }
        this.bookCode = bookCode;
    }

    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', code='" + bookCode + "'}";
    }
}
