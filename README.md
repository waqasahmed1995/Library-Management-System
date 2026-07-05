# Comprehensive Library Management System (Java)

A production-ready, dependency-free library management solution built with modern Java (JDK 21). The system handles core business domain logic for cataloging books, managing member profiles, handling temporal loan calculations, and generating automated system reports.

## 🚀 Key Features

- **Automated Tracking & Reporting:** Real-time generation of active loans, overdue statuses, and general library metrics.
- **Robust Business Validation:** Built-in safeguards preventing the deletion of members or books tied to active, unreturned loans.
- **Temporal Data Handling:** Architected `Loan` management tracking checkout dates, strict due windows, and dynamic overdue validation.
- **Decoupled Persistence Layer:** Designed with an isolated file-storage utility, serving as a clean drop-in swap for full database implementation.

## 🏗️ Architecture & Design Choices

The project follows clean object-oriented design principles, keeping data structures separated from orchestrating business rules:

- **Domain Models (`Book`, `Member`, `Loan`):** Clean, encapsulated objects managing their internal state.
- **Service Layer (`LibraryManager`):** The pure engine containing all business constraints and borrowing rules.
- **Data Layer (`FileStorage`):** An isolated utility executing raw text file persistence. 

> **Design Decision:** The system purposefully utilizes native text-file persistence instead of an external database engine to ensure a **zero-dependency runtime environment**. It compiles and executes flawlessly out of the box on any standard environment running JDK 21.

## 🛠️ Compilation & Execution

To compile and run this application end-to-end locally, run the following commands in your terminal:

```bash
# Clone the repository
git clone [https://github.com/YOUR_USERNAME/Library-Management-System.git](https://github.com/YOUR_USERNAME/Library-Management-System.git)
cd Library-Management-System

# Compile the source files into an output directory
javac -d out src/*.java

# Run the console interface application
java -cp out Main
