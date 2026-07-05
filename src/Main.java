import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Library Management System.
 * Presents a menu-driven interface over LibraryManager.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static LibraryManager library;

    public static void main(String[] args) {
        FileStorage storage = new FileStorage();
        library = new LibraryManager(storage);

        System.out.println("==================================================");
        System.out.println("   LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": addBook(); break;
                case "2": searchBook(); break;
                case "3": removeBook(); break;
                case "4": listBooks(); break;
                case "5": registerMember(); break;
                case "6": listMembers(); break;
                case "7": removeMember(); break;
                case "8": borrowBook(); break;
                case "9": returnBook(); break;
                case "10": listLoans(); break;
                case "11": System.out.println(library.generateReport()); break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option, please try again.\n");
            }
        }

        library.saveAll();
        System.out.println("Data saved. Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println(" 1. Add book");
        System.out.println(" 2. Search books");
        System.out.println(" 3. Remove book");
        System.out.println(" 4. List all books");
        System.out.println(" 5. Register member");
        System.out.println(" 6. List all members");
        System.out.println(" 7. Remove member");
        System.out.println(" 8. Borrow book");
        System.out.println(" 9. Return book");
        System.out.println("10. List all loans");
        System.out.println("11. Generate summary report");
        System.out.println(" 0. Save & exit");
        System.out.print("Choose an option: ");
    }

    private static void addBook() {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        int copies = readInt("Number of copies: ");
        library.addBook(isbn, title, author, copies);
        System.out.println("Book added/updated successfully.");
    }

    private static void searchBook() {
        System.out.print("Enter keyword (title, author, or ISBN): ");
        String keyword = scanner.nextLine().trim();
        List<Book> results = library.searchBooks(keyword);
        if (results.isEmpty()) {
            System.out.println("No matching books found.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private static void removeBook() {
        System.out.print("ISBN of book to remove: ");
        String isbn = scanner.nextLine().trim();
        boolean removed = library.removeBook(isbn);
        System.out.println(removed
                ? "Book removed."
                : "Could not remove book (not found, or a copy is currently on loan).");
    }

    private static void listBooks() {
        List<Book> all = library.getAllBooks();
        if (all.isEmpty()) {
            System.out.println("No books in catalog yet.");
        } else {
            all.forEach(System.out::println);
        }
    }

    private static void registerMember() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        Member m = library.registerMember(name, email, phone);
        System.out.println("Member registered with ID: " + m.getMemberId());
    }

    private static void listMembers() {
        List<Member> all = library.getAllMembers();
        if (all.isEmpty()) {
            System.out.println("No members registered yet.");
        } else {
            all.forEach(System.out::println);
        }
    }

    private static void removeMember() {
        System.out.print("Member ID to remove: ");
        String id = scanner.nextLine().trim();
        boolean removed = library.removeMember(id);
        System.out.println(removed
                ? "Member removed."
                : "Could not remove member (not found, or they have an outstanding loan).");
    }

    private static void borrowBook() {
        System.out.print("ISBN to borrow: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Member ID: ");
        String memberId = scanner.nextLine().trim();
        System.out.println(library.borrowBook(isbn, memberId));
    }

    private static void returnBook() {
        System.out.print("Loan ID to return: ");
        String loanId = scanner.nextLine().trim();
        System.out.println(library.returnBook(loanId));
    }

    private static void listLoans() {
        List<Loan> all = library.getAllLoans();
        if (all.isEmpty()) {
            System.out.println("No loans recorded yet.");
        } else {
            all.forEach(System.out::println);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
