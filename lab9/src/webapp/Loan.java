package webapp;

public class Loan {
    public String bookId;
    public String title;
    public String author;
    public String issueDate;

    public Loan() {}

    public Loan(String bookId, String title, String author, String issueDate) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.issueDate = issueDate;
    }
}
