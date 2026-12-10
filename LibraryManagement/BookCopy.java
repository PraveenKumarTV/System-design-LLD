public class BookCopy {
    int id;
    Book book;
    Rack rack;
    boolean available = true;

    public BookCopy(int id, Book book, Rack rack) {
        this.id = id;
        this.book = book;
        this.rack = rack;
    }
}
