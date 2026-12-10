import java.util.*;

public class Library {
    List<Person> persons = new ArrayList<>();
    List<Book> books = new ArrayList<>();
    List<BookCopy> copies = new ArrayList<>();
    List<Rack> racks = new ArrayList<>();
    List<BookLoan> loans = new ArrayList<>();

    public void addPerson(Person p) {
        persons.add(p);
    }

    public void addBook(Book b) {
        books.add(b);
    }

    public void addRack(Rack r) {
        racks.add(r);
    }

    public void addCopy(BookCopy c) {
        copies.add(c);
        c.rack.addCopy(c);
    }

    public BookLoan borrowBook(int loanId, Person p, BookCopy c) {
        if (!c.available)
            throw new IllegalStateException("Book unavailable");

        BookLoan loan = new BookLoan(loanId, p, c);
        c.available = false;
        loans.add(loan);

        return loan;
    }

    public void returnBook(BookLoan loan) {
        loan.returnBook();
    }
}
