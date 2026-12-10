import java.time.LocalDate;

public class BookLoan {
    int id;
    Person person;
    BookCopy copy;
    LocalDate issueDate;
    LocalDate dueDate;
    LocalDate returnDate;

    public BookLoan(int id, Person person, BookCopy copy) {
        this.id = id;
        this.person = person;
        this.copy = copy;
        this.issueDate = LocalDate.now();
        this.dueDate = issueDate.plusDays(14);
    }

    public void returnBook() {
        if (returnDate != null)
            throw new IllegalStateException("Already returned");

        returnDate = LocalDate.now();
        copy.available = true;
    }
}
