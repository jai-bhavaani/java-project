package com.example.librarysystem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class Admin extends User {
    private String department;

    protected Admin() {}

    public Admin(String name, String email, String department) {
        super(name, email);
        this.department = department;
    }

    public String getDepartment() { return department; }
}
