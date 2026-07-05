import java.io.Serializable;

/**
 * Represents a registered library member.
 */
public class Member implements Serializable {
    private String memberId;
    private String name;
    private String email;
    private String phone;

    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public String toFileLine() {
        return memberId + "|" + name + "|" + email + "|" + phone;
    }

    public static Member fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        return new Member(parts[0], parts[1], parts[2], parts[3]);
    }

    @Override
    public String toString() {
        return String.format("ID: %-8s | NAME: %-20s | EMAIL: %-27s | PHONE: %s", memberId, name, email, phone);
    }
}
