# CampusERP — Mini College ERP System

A beginner-friendly, educational desktop College ERP application built using **Java**, **Java Swing**, **JDBC**, and **PostgreSQL**, aligned with the **OOPS using Java (CS2001)** third-semester syllabus.

---

## 1. Prerequisites

- **Java Development Kit (JDK)** (JDK 8 or newer; verified compiling with JDK 26.0.2)
- **PostgreSQL** (local server running on port `5432`, or custom host/port)
- **PostgreSQL JDBC Driver JAR** (e.g., `postgresql-42.7.x.jar`) placed in the `lib/` folder

---

## 2. Project Structure

```text
CampusERP/
├── database_setup.sql          # PostgreSQL schema & synthetic sample data
├── README.md                   # Setup, diagrams, concepts, and viva guide
├── lib/                        # Place postgresql-*.jar here
├── out/                        # Compiled .class files
└── src/
    ├── Main.java               # Entry point (launches ERPFrame on Swing EDT)
    ├── DatabaseConnection.java # Centralized PostgreSQL JDBC connection helper
    ├── ConnectionTest.java     # Standalone console JDBC connection test
    ├── Student.java            # Student model (fields, constructors, getters/setters)
    ├── ERPDatabase.java        # All SQL CRUD & aggregate queries via PreparedStatement
    ├── UITheme.java            # Shared Swing colors, fonts, and button helpers
    ├── LoginPanel.java         # Demo admin login + PostgreSQL session settings
    ├── ERPFrame.java           # Main JFrame, dark navy sidebar, CardLayout navigation
    ├── DashboardPanel.java     # Live PostgreSQL statistic cards + quick navigation
    ├── StudentPanel.java       # Student Add, View, Search, Update, Delete
    ├── AttendancePanel.java    # Daily attendance marking, update, history & %
    ├── ResultPanel.java        # Marks entry/update, total, average, grade & pass/fail
    └── FeePanel.java           # Semester fee setup, simulated payment & receipt
```

---

## 3. Database Setup

1. Start your local PostgreSQL server.
2. Create the database:
   ```sql
   CREATE DATABASE campus_erp;
   ```
3. Run `database_setup.sql` against `campus_erp` (via `psql` or pgAdmin):
   ```powershell
   psql -U postgres -d campus_erp -f database_setup.sql
   ```
   This creates the four tables (`students`, `attendance`, `results`, `fees`) with primary keys, foreign keys (`ON DELETE RESTRICT`), unique constraints, check constraints, and 5 synthetic sample students.

---

## 4. Compile and Run

From the `CampusERP` directory:

**Compile all Java files:**
```powershell
javac -d out src\*.java
```

**Run standalone JDBC connection test (optional):**
```powershell
java -cp "out;lib\postgresql-42.7.x.jar" ConnectionTest
```

**Run CampusERP GUI application:**
```powershell
java -cp "out;lib\postgresql-42.7.x.jar" Main
```

**Demo Login Credentials:**
- **Admin Username:** `admin`
- **Admin Password:** `admin123`
- **PostgreSQL Settings:** Enter your local PostgreSQL username and password in the right-hand card on the Login screen (stored in memory for the session; never hardcoded in source code).

---

## 5. Simple ER Diagram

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

## 6. Simple Class Responsibility Diagram

```mermaid
classDiagram
    class Main {
        +main(String[] args)
        +run()
    }
    class ERPFrame {
        -CardLayout rootLayout
        -CardLayout contentLayout
        +onLoginSuccess()
        +showScreen(String name)
    }
    class ERPDatabase {
        +getAllStudents()
        +addStudent(Student)
        +markAttendance(...)
        +getResultsSummary(...)
        +recordPayment(...)
    }
    class DatabaseConnection {
        +configure(...)
        +connect() Connection
        +closeConnection(Connection)
    }
    class Student {
        -int studentId
        -String rollNumber
        -String name
        -String department
        -int semester
    }

    Main --> ERPFrame : launches
    ERPFrame --> LoginPanel
    ERPFrame --> DashboardPanel
    ERPFrame --> StudentPanel
    ERPFrame --> AttendancePanel
    ERPFrame --> ResultPanel
    ERPFrame --> FeePanel
    ERPDatabase --> DatabaseConnection : uses
    ERPDatabase --> Student : returns/accepts
    DashboardPanel --> ERPDatabase
    StudentPanel --> ERPDatabase
    AttendancePanel --> ERPDatabase
    ResultPanel --> ERPDatabase
    FeePanel --> ERPDatabase
```

---

## 7. Syllabus-to-Feature Mapping (CS2001)

| Handout Module | Java Concepts Used | Where Used in CampusERP |
| --- | --- | --- |
| **Module 1 (CO1)** | Classes, objects, constructors, `private`/`public`, `static` methods, `this`, loops, conditions | `Student.java`, `UITheme.java`, `DatabaseConnection.java`, validation logic |
| **Module 2 (CO2)** | Inheritance (`extends JPanel`, `extends JFrame`), Interfaces (`implements ActionListener`, `ListSelectionListener`, `Runnable`), `toString()` overriding | All GUI panels, `ERPFrame.java`, `Main.java`, `Student.toString()` |
| **Module 3 (CO3)** | `try / catch / finally`, `throws SQLException`, `NumberFormatException`, `IllegalArgumentException` | `ERPDatabase.java`, `DatabaseConnection.java`, input validation in panels |
| **Module 4 (CO4)** | `String`, `StringBuilder`, `ArrayList<Student>`, `ArrayList<String>` | Search, reports, receipts, and student lists across panels |
| **Module 5 (CO5)** | Swing (`JFrame`, `JPanel`, `JLabel`, `JButton`, `JTextField`, `JTextArea`, `JPasswordField`, `JRadioButton`, `JComboBox`, `JList`, `JScrollPane`), Layouts (`BorderLayout`, `FlowLayout`, `GridLayout`, `CardLayout`), `Color`, `Font`, JDBC (`DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`) | Entire GUI and `ERPDatabase.java` / `DatabaseConnection.java` |

---

## 8. How Swing and JDBC Work Together

1. **Swing Event Loop:** `Main` launches `ERPFrame` on Swing's Event Dispatch Thread (`SwingUtilities.invokeLater`). When the user clicks a button, Swing fires an `ActionEvent` to the panel's `actionPerformed(ActionEvent e)` method.
2. **Input Validation:** The panel validates text fields (e.g., non-empty strings, semester `1-8`, marks `0-100`, date `YYYY-MM-DD`) before touching the database.
3. **JDBC Execution:** The panel calls a method on `ERPDatabase`, which asks `DatabaseConnection.connect()` for a PostgreSQL `Connection` via `DriverManager.getConnection(...)`.
4. **Parameterized Queries:** `ERPDatabase` uses `PreparedStatement` with `?` placeholders so user input (including apostrophes) is safely passed to PostgreSQL without SQL injection.
5. **Cleanup & UI Refresh:** `finally` blocks close `ResultSet`, `PreparedStatement`, and `Connection`. The panel then refreshes its `JList`, `JComboBox`, or `JTextArea` and updates the status `JLabel`.

---

## 9. Beginner-Friendly Viva Q&A

1. **Q: Why did you use `CardLayout` in `ERPFrame`?**  
   **A:** `CardLayout` lets us keep one main `JFrame` and switch cleanly between screens (Dashboard, Students, Attendance, Results, Fees) without opening multiple popup windows.

2. **Q: What is the difference between `Statement` and `PreparedStatement`?**  
   **A:** `PreparedStatement` pre-compiles SQL with `?` placeholders. It prevents SQL injection and safely handles special characters like apostrophes (`O'Connor`).

3. **Q: Why is `student_id` used as the foreign key instead of `roll_number`?**  
   **A:** `student_id` is an internal auto-generated integer (`SERIAL PRIMARY KEY`) that never changes, whereas a student's roll number might be corrected or updated.

4. **Q: Why do you block deleting a student who has attendance, result, or fee records?**  
   **A:** Because those tables reference `students(student_id)` with `ON DELETE RESTRICT`. Blocking deletion prevents accidental loss of academic and financial history.

5. **Q: How do you prevent fee overpayment?**  
   **A:** `ERPDatabase.recordPayment()` runs a single conditional SQL `UPDATE` checking `(paid_amount + ?) <= total_fee`. If the payment exceeds the pending balance, 0 rows are updated and the GUI rejects it.

6. **Q: Why are `ResultSet`, `PreparedStatement`, and `Connection` closed in `finally`?**  
   **A:** The `finally` block always executes even if an `SQLException` occurs, ensuring database connections are not leaked.

7. **Q: How is OOP demonstrated in this project?**  
   **A:** Encapsulation (`Student` private fields + getters/setters), Inheritance (`StudentPanel extends JPanel`, `ERPFrame extends JFrame`), Interfaces (`implements ActionListener`), and Method Overriding (`Student.toString()`, `actionPerformed()`).

---

## 10. Test Report

- **Compilation (`javac -Xlint:unchecked -d out src\*.java`):** Verified in local environment (see final summary for exact output).
- **Live PostgreSQL & GUI Acceptance Tests:** Not executed in the assistant's environment because PostgreSQL and the PostgreSQL JDBC driver JAR are not installed in this environment. Run `database_setup.sql` and test all scenarios locally using the checklist in `CampusERP_Project_Roadmap.md`.
