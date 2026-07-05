import java.io.Serializable;
import java.time.LocalDate;

/**
 * Represents a single borrow transaction linking a Book and a Member.
 */
public class Loan implements Serializable {
    private String loanId;
    private String isbn;
    private String memberId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null if not yet returned

    public static final int LOAN_PERIOD_DAYS = 14;

    public Loan(String loanId, String isbn, String memberId, LocalDate borrowDate) {
        this.loanId = loanId;
        this.isbn = isbn;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(LOAN_PERIOD_DAYS);
        this.returnDate = null;
    }

    public Loan(String loanId, String isbn, String memberId, LocalDate borrowDate,
                LocalDate dueDate, LocalDate returnDate) {
        this.loanId = loanId;
        this.isbn = isbn;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getLoanId() { return loanId; }
    public String getIsbn() { return isbn; }
    public String getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    public long daysOverdue(LocalDate today) {
        if (!isOverdue(today)) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
    }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public String toFileLine() {
        return loanId + "|" + isbn + "|" + memberId + "|" + borrowDate + "|" + dueDate + "|"
                + (returnDate == null ? "NULL" : returnDate.toString());
    }

    public static Loan fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        LocalDate borrow = LocalDate.parse(parts[3]);
        LocalDate due = LocalDate.parse(parts[4]);
        LocalDate ret = parts[5].equals("NULL") ? null : LocalDate.parse(parts[5]);
        return new Loan(parts[0], parts[1], parts[2], borrow, due, ret);
    }

    @Override
    public String toString() {
        return String.format("Loan #%-6s | ISBN: %-12s | Member: %-8s | Borrowed: %s | Due: %s | %s",
                loanId, isbn, memberId, borrowDate, dueDate,
                isReturned() ? "Returned " + returnDate : "OUTSTANDING");
    }
}
