package com.coursemanagement.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Enrollment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String studentUsername;
    private String courseId;
    private LocalDateTime enrollmentDate;
    private String status; // ENROLLED, DROPPED, COMPLETED

    public Enrollment() {
        this.enrollmentDate = LocalDateTime.now();
        this.status = "ENROLLED";
    }

    public Enrollment(String studentUsername, String courseId) {
        this();
        this.studentUsername = studentUsername;
        this.courseId = courseId;
    }

    // Getters and Setters
    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public LocalDateTime getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDateTime enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Enrollment that = (Enrollment) obj;
        return Objects.equals(studentUsername, that.studentUsername) && Objects.equals(courseId, that.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentUsername, courseId);
    }
}
