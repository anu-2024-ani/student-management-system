package com.studentms.model;

/** One row of the students table. */
public class Student {
    private int id;
    private String rollNo;
    private String name;
    private String email;
    private String course;
    private int semester;
    private String phone; // empty string means "no phone"

    public Student(int id, String rollNo, String name, String email,
                   String course, int semester, String phone) {
        this.id = id;
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.course = course;
        this.semester = semester;
        this.phone = phone == null ? "" : phone;
    }

    public int getId() { return id; }
    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public int getSemester() { return semester; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setCourse(String course) { this.course = course; }
    public void setSemester(int semester) { this.semester = semester; }
    public void setPhone(String phone) { this.phone = phone == null ? "" : phone; }
}
