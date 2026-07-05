import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles loading and saving Books, Members, and Loans to simple
 * pipe-delimited text files so the library's state survives restarts.
 * This is a lightweight stand-in for a real database layer.
 */
public class FileStorage {
    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + "/books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + "/members.txt";
    private static final String LOANS_FILE = DATA_DIR + "/loans.txt";

    public FileStorage() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    public List<Book> loadBooks() {
        return loadLines(BOOKS_FILE, Book::fromFileLine);
    }

    public void saveBooks(Collection<Book> books) {
        saveLines(BOOKS_FILE, books, Book::toFileLine);
    }

    public List<Member> loadMembers() {
        return loadLines(MEMBERS_FILE, Member::fromFileLine);
    }

    public void saveMembers(Collection<Member> members) {
        saveLines(MEMBERS_FILE, members, Member::toFileLine);
    }

    public List<Loan> loadLoans() {
        return loadLines(LOANS_FILE, Loan::fromFileLine);
    }

    public void saveLoans(Collection<Loan> loans) {
        saveLines(LOANS_FILE, loans, Loan::toFileLine);
    }

    private <T> List<T> loadLines(String path, java.util.function.Function<String, T> parser) {
        List<T> result = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return result;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    result.add(parser.apply(line));
                } catch (Exception parseEx) {
                    System.err.println("Skipping malformed line in " + path + ": " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading " + path + ": " + e.getMessage());
        }
        return result;
    }

    private <T> void saveLines(String path, Collection<T> items, java.util.function.Function<T, String> serializer) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (T item : items) {
                writer.write(serializer.apply(item));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing " + path + ": " + e.getMessage());
        }
    }
}
