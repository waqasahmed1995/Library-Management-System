import java.io.Serializable;

/**
 * Represents a book in the library catalog.
 */
public class Book implements Serializable {
    private String isbn;
    private String title;
    private String author;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // Used when loading from file, where availableCopies is already tracked
    public Book(String isbn, String title, String author, int totalCopies, int availableCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }

    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void incrementAvailable() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    public void decrementAvailable() {
        if (availableCopies > 0) {
            availableCopies--;
        }
    }

    /** Serialize this record to a pipe-delimited line for file storage. */
    public String toFileLine() {
        return isbn + "|" + title + "|" + author + "|" + totalCopies + "|" + availableCopies;
    }

    /** Rebuild a Book from a pipe-delimited line written by toFileLine(). */
    public static Book fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        String isbn = parts[0];
        String title = parts[1];
        String author = parts[2];
        int total = Integer.parseInt(parts[3]);
        int available = Integer.parseInt(parts[4]);
        return new Book(isbn, title, author, total, available);
    }

    @Override
    public String toString() {
        return String.format("ISBN: %-15s | TITLE: %-38s | AUTHOR: %-25s | Copies: %d/%d %s",
                isbn, title, author, availableCopies, totalCopies,
                isAvailable() ? "" : "(ALL BORROWED)");
    }
}
