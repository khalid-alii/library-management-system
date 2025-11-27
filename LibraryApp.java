import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class LibraryApp {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final LibraryManager MANAGER = new LibraryManager();

    public static void main(String[] args) {
        printWelcome();

        boolean exit = false;
        while (!exit) {
            showMenu();
            int choice = readInt("Select an option: ");

            switch (choice) {
                case 1 -> addBookFlow();
                case 2 -> searchBookFlow();
                case 3 -> displayBooksFlow();
                case 4 -> borrowBookFlow();
                case 5 -> returnBookFlow();
                case 6 -> summaryFlow();
                case 0 -> {
                    exit = true;
                    System.out.println("\nThank you for using the Library Management System. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
    }

    private static void printWelcome() {
        System.out.println("==========================================");
        System.out.println("      City University Library System");
        System.out.println("==========================================");
    }

    private static void showMenu() {
        System.out.println("""

                --------- MAIN MENU ---------
                1. Add Book
                2. Search Book
                3. Display All Books
                4. Borrow Book
                5. Return Book
                6. Show Summary
                0. Exit
                """);
    }

    private static void addBookFlow() {
        System.out.println("\n--- Add Book ---");
        String id = promptUniqueId();
        String title = promptNonEmptyString("Enter book title: ");
        String author = promptNonEmptyString("Enter author name: ");
        String genre = promptNonEmptyString("Enter genre: ");
        int year = promptPositiveInt("Enter publication year (e.g., 2020): ");

        Book book = new Book(id, title, author, genre, year);
        MANAGER.addBook(book);
        System.out.printf("Book '%s' added successfully.%n", title);
    }

    private static void searchBookFlow() {
        System.out.println("\n--- Search Book ---");
        String keyword = promptNonEmptyString("Enter ID or keyword to search: ");
        List<Book> results = MANAGER.search(keyword);

        if (results.isEmpty()) {
            System.out.println("No matching books were found.");
        } else {
            System.out.printf("Found %d result(s):%n", results.size());
            results.forEach(book -> System.out.println(book.describe()));
        }
    }

    private static void displayBooksFlow() {
        System.out.println("\n--- Display Books ---");
        if (MANAGER.isEmpty()) {
            System.out.println("No books have been added yet.");
            return;
        }

        MANAGER.getAllBooks().forEach(book -> System.out.println(book.describe()));
    }

    private static void borrowBookFlow() {
        System.out.println("\n--- Borrow Book ---");
        if (MANAGER.isEmpty()) {
            System.out.println("No books available to borrow. Please add books first.");
            return;
        }

        String id = promptNonEmptyString("Enter book ID to borrow: ");
        Optional<Book> target = MANAGER.findById(id);

        if (target.isEmpty()) {
            System.out.println("Book ID not found.");
            return;
        }
        Book book = target.get();
        if (book.isBorrowed()) {
            System.out.printf("Book '%s' is already borrowed by %s.%n", book.getTitle(), book.getBorrowerName());
            return;
        }

        String borrower = promptNonEmptyString("Enter borrower name: ");
        MANAGER.borrowBook(book.getId(), borrower, LocalDate.now());
        System.out.printf("Book '%s' successfully borrowed by %s.%n", book.getTitle(), borrower);
    }

    private static void returnBookFlow() {
        System.out.println("\n--- Return Book ---");
        if (MANAGER.isEmpty()) {
            System.out.println("No books available in the system. Please add books first.");
            return;
        }

        String id = promptNonEmptyString("Enter book ID to return: ");
        Optional<Book> target = MANAGER.findById(id);

        if (target.isEmpty()) {
            System.out.println("Book ID not found.");
            return;
        }

        Book book = target.get();
        if (!book.isBorrowed()) {
            System.out.println("This book is not currently borrowed.");
            return;
        }

        MANAGER.returnBook(book.getId());
        System.out.printf("Book '%s' has been returned. Thank you!%n", book.getTitle());
    }

    private static void summaryFlow() {
        System.out.println("\n--- Library Summary ---");
        LibrarySummary summary = MANAGER.buildSummary();
        System.out.printf("Total books    : %d%n", summary.totalBooks());
        System.out.printf("Borrowed books : %d%n", summary.borrowedCount());
        System.out.printf("Available books: %d%n", summary.availableCount());

        if (!summary.borrowedTitles().isEmpty()) {
            System.out.println("Borrowed list:");
            summary.borrowedTitles().forEach(title -> System.out.println("- " + title));
        }
    }

    // region Input Helpers
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static int promptPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be positive. Try again.");
        }
    }

    private static String promptNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be blank. Please try again.");
        }
    }

    private static String promptUniqueId() {
        while (true) {
            String id = promptNonEmptyString("Enter unique book ID: ");
            if (MANAGER.exists(id)) {
                System.out.println("ID already exists. Please enter a different ID.");
            } else {
                return id;
            }
        }
    }   // endregion
}