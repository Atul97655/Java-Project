# CampusERP — Mini College ERP System (Unified Single-File Edition)

A comprehensive, educational desktop College ERP application built using **Java**, **Java Swing**, **JDBC**, and **PostgreSQL**, strictly aligned with the **Object-Oriented Programming using Java (CS2001)** syllabus.

---

## 1. Highlights of the Unified Edition

* **Single-File Architecture:** The complete project (Models, JDBC Data Access Layer, Design System Theme, and all Swing Panels) is unified into one cohesive file: [`src/CampusERP.java`](src/CampusERP.java).
* **Modernized User Interface:**
  * **Slate & Royal Blue Design System:** Professional color palette (`#0F172A`, `#2563EB`, `#10B981`, `#EF4444`).
  * **Interactive Rounded Components:** Smooth hover effects, elevated white cards, custom font anti-aliasing.
  * **Custom List Rendering:** Modern student records with icons, department badges, and alternate row styling.
  * **Visual Financial Receipts & Transcripts:** Formatted grade reports and semester fee payment slips.
* **Database Connectivity:** Direct PostgreSQL JDBC integration with parameterized `PreparedStatement` queries and transactional safety (`ON DELETE RESTRICT`).

---

## 2. Prerequisites

* **Java Development Kit (JDK):** JDK 8 or newer (tested & verified on JDK 24.0.2).
* **PostgreSQL Server:** Running locally on port `5432` (or custom host).
* **PostgreSQL JDBC Driver:** Included in [`lib/postgresql-42.7.4.jar`](lib/postgresql-42.7.4.jar).

---

## 3. Project Structure

```text
Java-Project/
├── database_setup.sql          # PostgreSQL schema DDL & synthetic sample records
├── README.md                   # System documentation, ER diagrams & viva notes
├── lib/
│   └── postgresql-42.7.4.jar   # Official PostgreSQL JDBC Driver
├── out/                        # Compiled bytecode (.class binaries)
└── src/
    └── CampusERP.java          # Complete Unified Single-File Application
```

---

## 4. Database Setup

1. Start your PostgreSQL service.
2. Create the target database:
   ```sql
   CREATE DATABASE campus_erp;
   ```
3. Initialize tables and seed data using `psql`:
   ```powershell
   psql -U postgres -d campus_erp -f database_setup.sql
   ```

---

## 5. Compile and Run Instructions

Navigate to the project root directory:
```powershell
cd Java-Project
```

### Compile:
```powershell
javac -cp "lib\postgresql-42.7.4.jar" -d out src\CampusERP.java
```

### Run:
```powershell
java -cp "out;lib\*" CampusERP
```
*(Alternatively, you can also run `java -cp "out;lib\*" Main`)*

### Default Credentials:
* **Administrator Username:** `admin`
* **Administrator Password:** `admin123`
* **PostgreSQL Session Config:** Pre-filled with default host `localhost`, port `5432`, and database `campus_erp`.

---

## 6. Architecture & Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    STUDENTS ||--o{ ATTENDANCE : "has"
    STUDENTS ||--o{ RESULTS : "scores"
    STUDENTS ||--o{ FEES : "pays"

    STUDENTS {
        int student_id PK
        varchar roll_number UK
        varchar name
        varchar department
        int semester
    }
    ATTENDANCE {
        int attendance_id PK
        int student_id FK
        date attendance_date
        varchar status
    }
    RESULTS {
        int result_id PK
        int student_id FK
        int semester
        varchar subject
        int marks
    }
    FEES {
        int fee_id PK
        int student_id FK
        int semester
        int total_fee
        int paid_amount
    }
```

---

## 7. Syllabus Mapping (OOPS using Java - CS2001)

| Module | Core Java Concept | Implementation in CampusERP |
|---|---|---|
| **Module 1 (CO1)** | Encapsulation, Classes, Constructors, Methods | `class Student` (private attributes, accessors/mutators), `DatabaseConnection` |
| **Module 2 (CO2)** | Inheritance, Interfaces, Polymorphism | `ERPFrame extends JFrame`, Panels `extends JPanel`, `implements ActionListener`, `ListSelectionListener` |
| **Module 3 (CO3)** | Exception Handling | `try-catch-finally`, `SQLException`, `NumberFormatException`, closing JDBC resources in `finally` |
| **Module 4 (CO4)** | Collections & Generics | `ArrayList<Student>`, `ArrayList<String>`, `DefaultListModel<Student>`, `StringBuilder` |
| **Module 5 (CO5)** | Swing GUI & JDBC Connectivity | `JFrame`, `CardLayout`, `BorderLayout`, `PreparedStatement`, `ResultSet`, `DriverManager` |

---

## 8. Academic Viva Q&A Guide

1. **Why is a single file advantageous for academic submission?**  
   It eliminates classpath discrepancies and multi-file dependencies, allowing examiners to compile and inspect the entire system with a single command.
2. **How is SQL injection prevented?**  
   All queries in `ERPDatabase` exclusively utilize `PreparedStatement` with parameterized placeholders (`?`).
3. **How does `CardLayout` optimize memory?**  
   `ERPFrame` loads panels once into memory and swaps views instantly without creating or disposing multiple window frames.
4. **Why is `ON DELETE RESTRICT` enforced on student foreign keys?**  
   To prevent accidental deletion of a student whose academic results, attendance history, or financial ledger entries are active.
