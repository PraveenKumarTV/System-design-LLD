public class Main {
    public static void main(String[] args) {

        Library library = new Library();

        Person person = new Person(1, "John");
        Book book = new Book("ISBN101", "Clean Code", "Robert Martin");

        Rack rack = new Rack(1);
        library.addPerson(person);
        library.addBook(book);
        library.addRack(rack);

        BookCopy copy1 = new BookCopy(101, book, rack);
        BookCopy copy2 = new BookCopy(102, book, rack);

        library.addCopy(copy1);
        library.addCopy(copy2);

        BookLoan loan = library.borrowBook(1, person, copy1);

        System.out.println("Borrowed: " + loan.copy.book.title);
        System.out.println("Due date: " + loan.dueDate);

        library.returnBook(loan);

        System.out.println("Returned: " + loan.copy.book.title);
    }
}
