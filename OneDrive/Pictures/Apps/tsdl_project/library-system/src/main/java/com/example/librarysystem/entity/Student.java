package com.example.librarysystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student extends User {
    @Column(unique = true, nullable = false)
    private String studentId;

    private String major;

    protected Student() {}

    public Student(String name, String email, String studentId, String major) {
        super(name, email);
        this.studentId = studentId;
        this.major = major;
    }

    public String getStudentId() { return studentId; }
    public String getMajor() { return major; }
}
