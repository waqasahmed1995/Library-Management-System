import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business logic for the library: cataloging books, registering
 * members, and handling the borrow/return workflow with overdue tracking.
 */
public class LibraryManager {
    private Map<String, Book> books = new LinkedHashMap<>();       // key: isbn
    private Map<String, Member> members = new LinkedHashMap<>();   // key: memberId
    private Map<String, Loan> loans = new LinkedHashMap<>();       // key: loanId

    private final FileStorage storage;
    private int nextMemberSeq = 1;
    private int nextLoanSeq = 1;

    public LibraryManager(FileStorage storage) {
        this.storage = storage;
        load();
    }

    // ---------- Persistence ----------

    private void load() {
        for (Book b : storage.loadBooks()) books.put(b.getIsbn(), b);
        for (Member m : storage.loadMembers()) {
            members.put(m.getMemberId(), m);
            nextMemberSeq = Math.max(nextMemberSeq, parseSeq(m.getMemberId()) + 1);
        }
        for (Loan l : storage.loadLoans()) {
            loans.put(l.getLoanId(), l);
            nextLoanSeq = Math.max(nextLoanSeq, parseSeq(l.getLoanId()) + 1);
        }
    }

    private int parseSeq(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void saveAll() {
        storage.saveBooks(books.values());
        storage.saveMembers(members.values());
        storage.saveLoans(loans.values());
    }

    // ---------- Book catalog ----------

    public boolean addBook(String isbn, String title, String author, int copies) {
        if (books.containsKey(isbn)) {
            // Same ISBN added again: treat as restocking existing title
            Book existing = books.get(isbn);
            existing.setTotalCopies(existing.getTotalCopies() + copies);
            existing.setAvailableCopies(existing.getAvailableCopies() + copies);
            return true;
        }
        books.put(isbn, new Book(isbn, title, author, copies));
        return true;
    }

    public boolean removeBook(String isbn) {
        Book book = books.get(isbn);
        if (book == null) return false;
        boolean hasOutstandingLoan = loans.values().stream()
                .anyMatch(l -> l.getIsbn().equals(isbn) && !l.isReturned());
        if (hasOutstandingLoan) {
            return false; // refuse to remove a book currently on loan
        }
        books.remove(isbn);
        return true;
    }

    public List<Book> searchBooks(String keyword) {
        String k = keyword.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(k)
                        || b.getAuthor().toLowerCase().contains(k)
                        || b.getIsbn().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public Book getBook(String isbn) {
        return books.get(isbn);
    }

    // ---------- Members ----------

    public Member registerMember(String name, String email, String phone) {
        String id = "M" + String.format("%04d", nextMemberSeq++);
        Member member = new Member(id, name, email, phone);
        members.put(id, member);
        return member;
    }

    public boolean removeMember(String memberId) {
        boolean hasOutstandingLoan = loans.values().stream()
                .anyMatch(l -> l.getMemberId().equals(memberId) && !l.isReturned());
        if (hasOutstandingLoan) return false;
        return members.remove(memberId) != null;
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(members.values());
    }

    public Member getMember(String memberId) {
        return members.get(memberId);
    }

    // ---------- Borrow / Return ----------

    public String borrowBook(String isbn, String memberId) {
        Book book = books.get(isbn);
        if (book == null) return "ERROR: No book found with ISBN " + isbn;
        Member member = members.get(memberId);
        if (member == null) return "ERROR: No member found with ID " + memberId;
        if (!book.isAvailable()) return "ERROR: No available copies of \"" + book.getTitle() + "\"";

        String loanId = "L" + String.format("%04d", nextLoanSeq++);
        Loan loan = new Loan(loanId, isbn, memberId, LocalDate.now());
        loans.put(loanId, loan);
        book.decrementAvailable();

        return "SUCCESS: " + member.getName() + " borrowed \"" + book.getTitle()
                + "\" (Loan " + loanId + ", due " + loan.getDueDate() + ")";
    }

    public String returnBook(String loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null) return "ERROR: No loan found with ID " + loanId;
        if (loan.isReturned()) return "ERROR: Loan " + loanId + " was already returned on " + loan.getReturnDate();

        LocalDate today = LocalDate.now();
        loan.markReturned(today);
        Book book = books.get(loan.getIsbn());
        if (book != null) book.incrementAvailable();

        String overdueNote = "";
        if (today.isAfter(loan.getDueDate())) {
            long lateDays = java.time.temporal.ChronoUnit.DAYS.between(loan.getDueDate(), today);
            overdueNote = " (" + lateDays + " day(s) overdue)";
        }
        return "SUCCESS: Loan " + loanId + " returned" + overdueNote;
    }

    public List<Loan> getAllLoans() {
        return new ArrayList<>(loans.values());
    }

    public List<Loan> getOutstandingLoans() {
        return loans.values().stream().filter(l -> !l.isReturned()).collect(Collectors.toList());
    }

    public List<Loan> getOverdueLoans() {
        LocalDate today = LocalDate.now();
        return loans.values().stream()
                .filter(l -> l.isOverdue(today))
                .collect(Collectors.toList());
    }

    // ---------- Reporting ----------

    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        LocalDate today = LocalDate.now();
        sb.append("========== LIBRARY SUMMARY REPORT ==========\n");
        sb.append("Generated: ").append(today).append("\n\n");

        sb.append(String.format("Total titles catalogued : %d%n", books.size()));
        int totalCopies = books.values().stream().mapToInt(Book::getTotalCopies).sum();
        int availableCopies = books.values().stream().mapToInt(Book::getAvailableCopies).sum();
        sb.append(String.format("Total copies            : %d (available: %d, on loan: %d)%n",
                totalCopies, availableCopies, totalCopies - availableCopies));
        sb.append(String.format("Registered members       : %d%n", members.size()));
        sb.append(String.format("Total loans issued       : %d%n", loans.size()));
        sb.append(String.format("Currently outstanding    : %d%n", getOutstandingLoans().size()));

        List<Loan> overdue = getOverdueLoans();
        sb.append(String.format("Overdue loans            : %d%n", overdue.size()));
        if (!overdue.isEmpty()) {
            sb.append("\n--- Overdue Details ---\n");
            for (Loan l : overdue) {
                Book b = books.get(l.getIsbn());
                Member m = members.get(l.getMemberId());
                sb.append(String.format(" - %s | \"%s\" | Member: %s | %d day(s) overdue%n",
                        l.getLoanId(),
                        b != null ? b.getTitle() : l.getIsbn(),
                        m != null ? m.getName() : l.getMemberId(),
                        l.daysOverdue(today)));
            }
        }
        sb.append("==============================================\n");
        return sb.toString();
    }
}
