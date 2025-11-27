import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates all book operations.
 */
public class LibraryManager {
    private final List<Book> books = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
    }

    public boolean exists(String id) {
        return books.stream().anyMatch(book -> book.getId().equalsIgnoreCase(id));
    }

    public Optional<Book> findById(String id) {
        return books.stream()
                .filter(book -> book.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public List<Book> search(String keyword) {
        return books.stream()
                .filter(book -> book.matchesKeyword(keyword))
                .toList();
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public boolean isEmpty() {
        return books.isEmpty();
    }

    public void borrowBook(String id, String borrowerName, LocalDate date) {
        findById(id).ifPresent(book -> book.borrow(borrowerName, date));
    }

    public void returnBook(String id) {
        findById(id).ifPresent(Book::markReturned);
    }

    public LibrarySummary buildSummary() {
        int total = books.size();
        int borrowed = (int) books.stream().filter(Book::isBorrowed).count();
        int available = total - borrowed;
        List<String> borrowedTitles = books.stream()
                .filter(Book::isBorrowed)
                .map(book -> String.format("%s (%s)", book.getTitle(), book.getBorrowerName()))
                .toList();
        return new LibrarySummary(total, borrowed, available, borrowedTitles);
    }
}