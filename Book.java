import java.time.LocalDate;
import java.util.Locale;

/**
 * Represents a single book record.
 */
public class Book {
    private final String id;
    private final String title;
    private final String author;
    private final String genre;
    private final int publicationYear;
    private boolean borrowed;
    private String borrowerName;
    private LocalDate borrowedDate;

    public Book(String id, String title, String author, String genre, int publicationYear) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publicationYear = publicationYear;
        this.borrowed = false;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void borrow(String borrowerName, LocalDate date) {
        this.borrowed = true;
        this.borrowerName = borrowerName;
        this.borrowedDate = date;
    }

    public void markReturned() {
        this.borrowed = false;
        this.borrowerName = null;
        this.borrowedDate = null;
    }

    public boolean matchesKeyword(String keyword) {
        String lower = keyword.toLowerCase(Locale.ROOT);
        return id.equalsIgnoreCase(keyword)
                || title.toLowerCase(Locale.ROOT).contains(lower)
                || author.toLowerCase(Locale.ROOT).contains(lower);
    }

    public String describe() {
        String status = borrowed
                ? String.format("Borrowed by %s on %s", borrowerName, borrowedDate)
                : "Available";
        return String.format("[ID:%s] \"%s\" by %s (%d, %s) - %s",
                id, title, author, publicationYear, genre, status);
    }
}