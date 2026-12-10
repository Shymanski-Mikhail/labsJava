package webapp;

public class Book {
    public String id;
    public String title;
    public String author;
    public int year;
    public String category;
    public double price;
    public int copies;
    public int available;

    public Book() {}

    public Book(String id, String title, String author, int year,
                String category, double price, int copies, int available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.category = category;
        this.price = price;
        this.copies = copies;
        this.available = available;
    }
}
