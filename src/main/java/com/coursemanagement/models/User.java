package com.coursemanagement.models;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Role {
        STUDENT, ADMIN
    }

    private String username;
    private String password;
    private Role role;
    private String fullName;
    private String email;
    private String program;
    private String semester;

    public User() {}

    public User(String username, String password, Role role, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }

    public User(String username, String password, Role role, String fullName, String email, String program, String semester) {
        this(username, password, role, fullName, email);
        this.program = program;
        this.semester = semester;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public boolean isStudent() { return role == Role.STUDENT; }
    public boolean isAdmin() { return role == Role.ADMIN; }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
