import java.util.*;

public class Rack {
    int id;
    List<BookCopy> copies = new ArrayList<>();

    public Rack(int id) {
        this.id = id;
    }

    public void addCopy(BookCopy copy) {
        copies.add(copy);
    }
}
