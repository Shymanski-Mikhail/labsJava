package webapp;

import java.util.ArrayList;
import java.util.List;

public class UserAccount {
    public String username;
    public String password;
    public String fullName;
    public String role; // "LIBRARIAN" или "READER"
    public List<Loan> loans = new ArrayList<>();

    public UserAccount() {}

    public UserAccount(String username, String password, String fullName, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean isLibrarian() {
        return "LIBRARIAN".equalsIgnoreCase(role);
    }

    public boolean isReader() {
        return "READER".equalsIgnoreCase(role);
    }
}
