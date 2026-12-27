package com.studentms.dao;

import com.studentms.db.DBConnection;
import com.studentms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO (Data Access Object): the only class that talks to the database.
 * Every query uses a PreparedStatement, which keeps the app safe from SQL injection.
 */
public class StudentDAO {

    private static final String COLUMNS = "id, roll_no, name, email, course, semester, phone";

    /** CREATE */
    public void addStudent(Student s) throws SQLException {
        String sql = "INSERT INTO students (roll_no, name, email, course, semester, phone) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getCourse());
            ps.setInt(5, s.getSemester());
            setPhone(ps, 6, s.getPhone());
            ps.executeUpdate();
        }
    }

    /** READ: all students */
    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students ORDER BY roll_no";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** READ: one student by roll number, or null if not found */
    public Student findByRollNo(String rollNo) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students WHERE roll_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** SEARCH: partial match on name, roll number or course */
    public List<Student> search(String keyword) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students "
                   + "WHERE name LIKE ? OR roll_no LIKE ? OR course LIKE ? "
                   + "ORDER BY roll_no";
        String pattern = "%" + keyword + "%";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    /** UPDATE: returns true if a row was changed */
    public boolean updateStudent(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, course = ?, semester = ?, phone = ? "
                   + "WHERE roll_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getEmail());
            ps.setString(3, s.getCourse());
            ps.setInt(4, s.getSemester());
            setPhone(ps, 5, s.getPhone());
            ps.setString(6, s.getRollNo());
            return ps.executeUpdate() > 0;
        }
    }

    /** DELETE: returns true if a row was removed */
    public boolean deleteByRollNo(String rollNo) throws SQLException {
        String sql = "DELETE FROM students WHERE roll_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            return ps.executeUpdate() > 0;
        }
    }

    /** Report: number of students in each course (uses GROUP BY) */
    public Map<String, Integer> countByCourse() throws SQLException {
        String sql = "SELECT course, COUNT(*) AS total FROM students GROUP BY course ORDER BY course";
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("course"), rs.getInt("total"));
            }
        }
        return result;
    }

    // ---- helpers ----

    private static Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("roll_no"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("course"),
                rs.getInt("semester"),
                rs.getString("phone"));
    }

    private static void setPhone(PreparedStatement ps, int index, String phone) throws SQLException {
        if (phone == null || phone.isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, phone);
        }
    }
}
