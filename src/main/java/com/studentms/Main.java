package com.studentms;

import com.studentms.dao.StudentDAO;
import com.studentms.model.Student;
import com.studentms.util.InputUtil;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Map;

/** Console menu for the Student Management System. */
public class Main {

    private static final StudentDAO dao = new StudentDAO();

    public static void main(String[] args) {
        System.out.println("=== Student Management System ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = InputUtil.readInt("Choose an option: ", 0, 6);
            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> viewAll();
                    case 3 -> searchStudents();
                    case 4 -> updateStudent();
                    case 5 -> deleteStudent();
                    case 6 -> showCourseReport();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Could not save: " + duplicateMessage(e));
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search students");
        System.out.println("4. Update student");
        System.out.println("5. Delete student");
        System.out.println("6. Students per course");
        System.out.println("0. Exit");
    }

    // ---- menu actions ----

    private static void addStudent() throws SQLException {
        System.out.println("\n-- Add student --");
        String rollNo = InputUtil.readRequired("Roll number: ").toUpperCase();
        if (dao.findByRollNo(rollNo) != null) {
            System.out.println("A student with roll number " + rollNo + " already exists.");
            return;
        }
        String name = InputUtil.readRequired("Name: ");
        String email = InputUtil.readEmail("Email: ");
        String course = InputUtil.readRequired("Course (e.g. BCA): ");
        int semester = InputUtil.readInt("Semester (1-8): ", 1, 8);
        String phone = InputUtil.readPhone("Phone (10 digits, optional): ");

        dao.addStudent(new Student(0, rollNo, name, email, course, semester, phone));
        System.out.println("Student added.");
    }

    private static void viewAll() throws SQLException {
        System.out.println("\n-- All students --");
        printTable(dao.getAllStudents());
    }

    private static void searchStudents() throws SQLException {
        System.out.println("\n-- Search --");
        String keyword = InputUtil.readRequired("Name, roll number or course: ");
        printTable(dao.search(keyword));
    }

    private static void updateStudent() throws SQLException {
        System.out.println("\n-- Update student --");
        String rollNo = InputUtil.readRequired("Roll number of the student to update: ").toUpperCase();
        Student s = dao.findByRollNo(rollNo);
        if (s == null) {
            System.out.println("No student found with roll number " + rollNo + ".");
            return;
        }
        System.out.println("Press Enter to keep the current value.");

        String name = InputUtil.readOptional("Name [" + s.getName() + "]: ");
        if (!name.isEmpty()) s.setName(name);

        String email = InputUtil.readOptional("Email [" + s.getEmail() + "]: ");
        while (!email.isEmpty() && !InputUtil.isValidEmail(email)) {
            email = InputUtil.readOptional("  Invalid email, try again (or Enter to keep): ");
        }
        if (!email.isEmpty()) s.setEmail(email);

        String course = InputUtil.readOptional("Course [" + s.getCourse() + "]: ");
        if (!course.isEmpty()) s.setCourse(course);

        String sem = InputUtil.readOptional("Semester [" + s.getSemester() + "]: ");
        while (!sem.isEmpty() && !InputUtil.isValidSemester(sem)) {
            sem = InputUtil.readOptional("  Enter 1-8 (or Enter to keep): ");
        }
        if (!sem.isEmpty()) s.setSemester(Integer.parseInt(sem));

        String shownPhone = s.getPhone().isEmpty() ? "none" : s.getPhone();
        String phone = InputUtil.readOptional("Phone [" + shownPhone + "]: ");
        while (!phone.isEmpty() && !InputUtil.isValidPhone(phone)) {
            phone = InputUtil.readOptional("  Must be 10 digits (or Enter to keep): ");
        }
        if (!phone.isEmpty()) s.setPhone(phone);

        if (dao.updateStudent(s)) {
            System.out.println("Student updated.");
        } else {
            System.out.println("Nothing was updated.");
        }
    }

    private static void deleteStudent() throws SQLException {
        System.out.println("\n-- Delete student --");
        String rollNo = InputUtil.readRequired("Roll number of the student to delete: ").toUpperCase();
        Student s = dao.findByRollNo(rollNo);
        if (s == null) {
            System.out.println("No student found with roll number " + rollNo + ".");
            return;
        }
        if (InputUtil.confirm("Delete " + s.getName() + " (" + s.getRollNo() + ")?")) {
            dao.deleteByRollNo(rollNo);
            System.out.println("Student deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void showCourseReport() throws SQLException {
        System.out.println("\n-- Students per course --");
        Map<String, Integer> report = dao.countByCourse();
        if (report.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        report.forEach((course, total) -> System.out.printf("%-10s %d%n", course, total));
    }

    // ---- output helpers ----

    private static void printTable(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        String row = "%-10s %-22s %-28s %-8s %-4s %-10s%n";
        System.out.printf(row, "Roll no", "Name", "Email", "Course", "Sem", "Phone");
        System.out.println("-".repeat(86));
        for (Student s : students) {
            System.out.printf(row, s.getRollNo(), s.getName(), s.getEmail(),
                    s.getCourse(), s.getSemester(), s.getPhone().isEmpty() ? "-" : s.getPhone());
        }
        System.out.println(students.size() + " record(s)");
    }

    private static String duplicateMessage(SQLException e) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("roll_no")) return "that roll number already exists.";
        if (msg.contains("email")) return "that email is already used by another student.";
        return "the data breaks a database rule (" + msg + ").";
    }
}
