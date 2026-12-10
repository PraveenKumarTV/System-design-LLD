# Library Management System – LLD

## 1. ER Diagram

```mermaid
erDiagram
    FINE_POLICY ||--o{ PERSON : assigned_to
    PERSON ||--o{ BOOK_LOAN : borrows
    BOOK ||--o{ BOOK_COPY : has
    BOOK_COPY ||--o{ BOOK_LOAN : loan_history
    RACK ||--o{ BOOK_COPY : stores

    FINE_POLICY {
        int id PK
        string person_type
        decimal fine_per_day
        decimal max_fine
        int grace_period
    }

    PERSON {
        int id PK
        string name
        string type
        int fine_policy_id FK
        int max_books_allowed
    }

    BOOK {
        int id PK
        string name
        string ISBN
        string author
        string publisher
    }

    BOOK_COPY {
        int id PK
        int book_id FK
        string status
        int rack_id FK
    }

    RACK {
        int id PK
        string name
        string type
    }

    BOOK_LOAN {
        int id PK
        int person_id FK
        int book_copy_id FK
        date loan_date
        date due_date
        date returned_date
        decimal fine_amount
    }
```

### Entity Relationships

| Relationship | Cardinality |
|---|---|
| Book → BookCopy | One-to-Many |
| Rack → BookCopy | One-to-Many |
| Person → BookLoan | One-to-Many |
| BookCopy → BookLoan | One-to-Many (historical loans) |
| FinePolicy → Person | One-to-Many |

**Important:**
- `Book` represents a logical book, whereas `BookCopy` represents its physical copy.
- `BookLoan` maintains the borrowing history of each physical copy.
- A book copy can have only one active loan at a time.
- `FinePolicy` stores configurable fine rules for different person types.
- `FineCalculator` is a Java interface and does not require a database table.

---

## 2. Class Diagram

```mermaid
classDiagram
    class Library {
        -List~Book~ books
        -List~BookCopy~ copies
        -List~Person~ members
        -List~BookLoan~ loans
        +addBook(Book)
        +removeBook(int)
        +addMember(Person)
        +borrowBook(Person, BookCopy)
        +returnBook(BookLoan)
    }

    class Book {
        -int id
        -String name
        -String ISBN
        +getDetails()
    }

    class BookCopy {
        -int id
        -Book book
        -CopyStatus status
        -Rack rack
        +markAvailable()
        +markBorrowed()
    }

    class Rack {
        -int id
        -String name
        -String type
        +addCopy(BookCopy)
        +removeCopy(BookCopy)
    }

    class Person {
        -int id
        -String name
        -PersonType type
        -FinePolicy finePolicy
        -int maxBooksAllowed
        +getActiveLoans()
        +canBorrow()
    }

    class BookLoan {
        -int id
        -Person person
        -BookCopy copy
        -Date loanDate
        -Date dueDate
        -Date returnedDate
        -double fineAmount
        +closeLoan()
        +calculateOverdueDays()
    }

    class FinePolicy {
        -int id
        -PersonType personType
        -double finePerDay
        -double maxFine
        -int gracePeriod
    }

    class FineCalculator {
        <<interface>>
        +calculateFine(BookLoan, FinePolicy) double
    }

    class StudentFineCalculator {
        +calculateFine(BookLoan, FinePolicy) double
    }

    class FacultyFineCalculator {
        +calculateFine(BookLoan, FinePolicy) double
    }

    class GeneralFineCalculator {
        +calculateFine(BookLoan, FinePolicy) double
    }

    class FineCalculatorFactory {
        +getCalculator(PersonType) FineCalculator
    }

    Library o-- Book
    Library o-- BookCopy
    Library o-- Person
    Library o-- BookLoan

    Book "1" --> "*" BookCopy
    Rack "1" o-- "*" BookCopy
    Person "1" --> "*" BookLoan
    BookCopy "1" --> "*" BookLoan : loan history
    Person "*" --> "1" FinePolicy

    FineCalculator <|.. StudentFineCalculator
    FineCalculator <|.. FacultyFineCalculator
    FineCalculator <|.. GeneralFineCalculator

    FineCalculatorFactory ..> FineCalculator
    Library ..> FineCalculatorFactory
```

### Class Responsibilities

| Class | Responsibility |
|---|---|
| Library | Maintains library-related collections and coordinates operations. |
| Book | Represents book information. |
| BookCopy | Represents an individual physical copy and manages its availability. |
| Rack | Maintains rack information and associated copies. |
| Person | Represents a library member and manages borrowing eligibility. |
| BookLoan | Maintains loan details, due dates and return information. |
| FinePolicy | Stores configurable fine rules. |
| FineCalculator | Defines the fine calculation contract. |
| StudentFineCalculator | Implements student fine calculation. |
| FacultyFineCalculator | Implements faculty fine calculation. |
| GeneralFineCalculator | Implements general member fine calculation. |
| FineCalculatorFactory | Selects the appropriate fine calculator. |

---

## 3. Borrowing Process

```mermaid
sequenceDiagram
    actor User
    participant Library
    participant Person
    participant BookCopy
    participant BookLoan

    User->>Library: borrowBook(person, copy)
    Library->>Person: canBorrow()?
    Person-->>Library: Allowed
    Library->>BookCopy: Check availability
    BookCopy-->>Library: Available
    Library->>BookLoan: Create loan
    Library->>BookCopy: markBorrowed()
    Library-->>User: Loan successful
```

### Steps

1. The user requests a book copy.
2. Library checks whether the person is eligible to borrow.
3. Person checks the borrowing limit.
4. Library checks whether the requested BookCopy is available.
5. A new BookLoan is created with loan date and due date.
6. BookCopy status changes to `BORROWED`.
7. The borrowing operation is completed.

---

## 4. Returning Process

```mermaid
sequenceDiagram
    actor User
    participant Library
    participant BookLoan
    participant FineCalculatorFactory
    participant FineCalculator
    participant BookCopy

    User->>Library: returnBook(loan)
    Library->>BookLoan: Calculate overdue days
    Library->>FineCalculatorFactory: getCalculator(personType)
    FineCalculatorFactory-->>Library: Calculator strategy
    Library->>FineCalculator: calculateFine(loan, policy)
    FineCalculator-->>Library: Fine amount
    Library->>BookLoan: Store fine amount
    Library->>BookLoan: Close loan
    Library->>BookCopy: markAvailable()
    Library-->>User: Return successful
```

### Steps

1. The user returns the borrowed book copy.
2. Library identifies the corresponding active BookLoan.
3. BookLoan calculates the overdue days using the due date and return date.
4. FineCalculatorFactory selects the appropriate calculator based on the person's type.
5. The selected FineCalculator calculates the fine using the associated FinePolicy.
6. The calculated fine is stored in BookLoan.
7. The loan is closed by recording the return date.
8. BookCopy status changes to `AVAILABLE`.

---

## 5. Design Patterns and Principles Used

### 1. Strategy Pattern

**Problem:** Different person types have different fine calculation rules. Implementing all rules inside one class using multiple conditions makes the code difficult to extend.

**Solution:** Create a common `FineCalculator` interface and provide separate implementations.

- StudentFineCalculator
- FacultyFineCalculator
- GeneralFineCalculator

Each implementation follows the same interface but provides its own calculation logic.

**Benefit:** New fine calculation strategies can be introduced without modifying existing implementations.

### 2. Factory Pattern

**Problem:** The application needs to select the correct FineCalculator based on the person's type.

**Solution:** Introduce `FineCalculatorFactory`, which returns the appropriate calculator implementation.

For example:

- STUDENT → StudentFineCalculator
- FACULTY → FacultyFineCalculator
- GENERAL → GeneralFineCalculator

**Benefit:** Object selection logic is separated from the actual fine calculation logic.

### 3. Single Responsibility Principle (SRP)

Each class has a focused responsibility.

Examples:

- Book manages book information.
- BookCopy manages the physical copy's status.
- BookLoan manages loan information.
- FineCalculator implementations handle fine calculation.

**Benefit:** Changes in one responsibility are less likely to affect unrelated classes.

### 4. Open/Closed Principle (OCP)

The design allows new fine calculation strategies to be added without changing the existing calculation implementations.

For example, introducing a new person type such as RESEARCHER can be handled by adding a new calculator implementation.

**Benefit:** The system can be extended without repeatedly modifying existing business logic.

*Note: The factory's selection logic may still need modification when adding a new type. A registry or configuration-based strategy lookup can reduce this dependency.*

### 5. Composition and Aggregation

These relationships represent how objects are associated with each other.

- Book contains information about its physical BookCopies.
- Rack maintains the BookCopies stored in it.
- Library maintains references to books, copies, members and loans.

**Benefit:** Objects can collaborate while keeping their responsibilities separate.

---

## 6. Possible Future Extensions

- **Person Types:** Add new member types such as Researcher and Guest with different borrowing limits and fine policies.
- **Payment Management:** Introduce `FinePayment` to support partial payments and payment history.
- **Notifications:** Introduce `NotificationService` for due date reminders, overdue alerts and fine notifications.
- **Reservation System:** Add `BookReservation` to support book reservations and waiting queues.
- **Multiple Branches:** Introduce `LibraryBranch` and `Floor` to support multiple library locations.
- **Fine Policies:** Extend `FinePolicy` to support configurable rates, grace periods and maximum fines.

## 7. Implementation Scope

The current codebase provides basic Java implementations for book management, member management, borrowing, returning and fine calculation without any types,  keeping the implementation easy to understand and suitable for learning LLD concepts.
