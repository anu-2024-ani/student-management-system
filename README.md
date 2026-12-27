# Student Management System

A console application to manage student records, built with **Java**, **JDBC** and **MySQL**.
It covers the four CRUD operations (Create, Read, Update, Delete) plus search and a small report.

<!-- TODO: add a screenshot of the app running: docs/screenshot.png -->
![Student Management System running in the terminal](docs/screenshot.png)

## Features

- Add a student (roll number, name, email, course, semester, phone)
- View all students in a table
- Search by name, roll number or course (partial match)
- Update a student; press Enter to keep a field unchanged
- Delete a student, with a confirmation step
- Report: number of students per course
- Input validation (email format, semester 1-8, 10-digit phone) and friendly messages for duplicate roll numbers or emails

## Tech stack

| Part | Technology |
| --- | --- |
| Language | Java 17 |
| Database | MySQL 8 |
| Connectivity | JDBC (`mysql-connector-j`) |
| Build tool | Maven |

## Database design

Single table: `students`

| Column | Type | Notes |
| --- | --- | --- |
| id | INT | Primary key, auto increment |
| roll_no | VARCHAR(20) | Unique, used to find a student |
| name | VARCHAR(100) | Required |
| email | VARCHAR(120) | Required, unique |
| course | VARCHAR(50) | Required |
| semester | TINYINT | Required, CHECK between 1 and 8 |
| phone | VARCHAR(15) | Optional |
| created_at | TIMESTAMP | Defaults to the current time |

## Project structure

```
student-management-system/
├── sql/
│   ├── schema.sql              creates the database and table
│   └── sample_data.sql         optional demo rows
├── config/
│   └── db.properties.example   copy to db.properties and add your password
├── src/main/java/com/studentms/
│   ├── Main.java               menu and user interaction
│   ├── model/Student.java      the Student object
│   ├── dao/StudentDAO.java     all SQL queries (PreparedStatement)
│   ├── db/DBConnection.java    opens the JDBC connection
│   └── util/InputUtil.java     reading and validating input
├── pom.xml
└── README.md
```

## How it works

`Main` shows the menu and calls `StudentDAO`. The DAO is the only class that runs SQL, and it uses
`PreparedStatement` for every query, which protects against SQL injection. `DBConnection` reads the
database details from `config/db.properties`, so no password is stored in the code.

## Setup

**You need:** JDK 17 or newer, MySQL 8, and Maven (or an IDE that supports Maven, such as IntelliJ or VS Code with the Java extensions).

1. Clone the repo
   ```bash
   git clone https://github.com/YOUR-USERNAME/student-management-system.git
   cd student-management-system
   ```
2. Create the database and table
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/sample_data.sql   # optional demo data
   ```
3. Add your database details
   ```bash
   cp config/db.properties.example config/db.properties      # Windows: copy config\db.properties.example config\db.properties
   ```
   Then open `config/db.properties` and set your MySQL password.
4. Run
   ```bash
   mvn compile exec:java
   ```

## Sample run

```
=== Student Management System ===

1. Add student
2. View all students
3. Search students
4. Update student
5. Delete student
6. Students per course
0. Exit
Choose an option: 2

-- All students --
Roll no    Name                   Email                        Course   Sem  Phone
--------------------------------------------------------------------------------------
BCA001     Aarav Sharma           aarav.sharma@example.com     BCA      4    9000000001
BCA002     Diya Verma             diya.verma@example.com       BCA      4    9000000002
2 record(s)
```

## What I learned

- Connecting Java to MySQL with JDBC and handling `SQLException`
- Writing CRUD queries with `PreparedStatement` and why it prevents SQL injection
- Separating code into model, DAO, database and UI layers
- Keeping secrets out of Git with a `.gitignore`d config file
- Using constraints (`UNIQUE`, `NOT NULL`, `CHECK`) so the database protects its own data

## Future improvements

- [ ] Add a login for admin users
- [ ] Export the student list to CSV
- [ ] Build a web or Swing interface on top of the same DAO
- [ ] Add JUnit tests for the validation helpers
