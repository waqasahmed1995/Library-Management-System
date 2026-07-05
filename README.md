# Library Management System (Java)

A console-based library management application built in plain Java (no external
dependencies). It covers the core CRUD/workflow features you'd expect from a
library system:

- **Book cataloging** — add, search (by title/author/ISBN), remove, and list books
- **Member management** — register, list, and remove members
- **Borrowing system** — borrow/return workflow with automatic due dates
  (14-day loan period) and overdue tracking
- **Reporting** — a summary report showing totals and any overdue loans
- **Persistence** — all data is saved to simple text files under `data/` and
  reloaded automatically the next time the app starts, so nothing is lost
  between sessions

## Project structure

```
LibraryManagementSystem/
├── src/
│   ├── Book.java            # Book model + file (de)serialization
│   ├── Member.java           # Member model + file (de)serialization
│   ├── Loan.java              # Loan model, due-date/overdue logic
│   ├── FileStorage.java      # Reads/writes data/*.txt files
│   ├── LibraryManager.java   # Core business logic (the "service" layer)
│   └── Main.java              # Console menu / entry point
├── data/                      # Created automatically at runtime
└── README.md
```

## How to compile and run

You need a JDK installed (Java 11+ is fine; this was built and tested on Java 21).

```bash
cd LibraryManagementSystem
javac -d out src/*.java
java -cp out Main
```

On exit (menu option `0`), all books, members, and loans are written to
`data/books.txt`, `data/members.txt`, and `data/loans.txt`. Delete those files
if you want to start from a clean slate.

## Example session

```
--- MENU ---
 1. Add book
 2. Search books
 3. Remove book
 4. List all books
 5. Register member
 6. List all members
 7. Remove member
 8. Borrow book
 9. Return book
10. List all loans
11. Generate summary report
 0. Save & exit
Choose an option: 1
ISBN: 9780134685991
Title: Effective Java
Author: Joshua Bloch
Number of copies: 3
Book added/updated successfully.
```

## Design notes

- **Why file-based persistence instead of JDBC/SQLite?** This keeps the
  project dependency-free and guaranteed to compile/run anywhere a JDK is
  installed — useful under a tight deadline. The `FileStorage` class is
  intentionally isolated behind simple `load`/`save` methods in
  `LibraryManager`, so it can be swapped for a real `JDBC` + SQLite
  `DatabaseStorage` class later without touching the business logic or the
  console UI. That's a natural next step if you want to demonstrate JDBC
  specifically for a job posting that asks for it.
- **IDs**: Members get auto-generated IDs like `M0001`, loans get `L0001`,
  etc., so you never have to type a UUID during a demo.
- **Data integrity**: Removing a book or member that has an outstanding
  (unreturned) loan is blocked, to avoid orphaned loan records.
- **Overdue logic**: A loan is overdue if it hasn't been returned and today's
  date is after its due date (borrow date + 14 days). The report lists each
  overdue loan with how many days late it is.

## Possible extensions (if time allows)

- Swap file storage for JDBC + SQLite (`DatabaseStorage` implementing the
  same load/save contract as `FileStorage`)
- Wrap the service layer in a small Spring Boot REST API
- Add fine calculation for overdue books
- Add unit tests (JUnit) for `LibraryManager`
