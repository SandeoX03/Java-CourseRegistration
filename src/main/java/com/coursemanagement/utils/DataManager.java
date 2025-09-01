package com.coursemanagement.utils;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.Enrollment;
import com.coursemanagement.models.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static final String USERS_FILE = "data/users.json";
    private static final String COURSES_FILE = "data/courses.json";
    private static final String ENROLLMENTS_FILE = "data/enrollments.json";

    // Configure ObjectMapper for pretty printing and Java 8 Date/Time API support
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT) // Pretty print JSON
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES) // Ignore unknown properties during deserialization
            .registerModule(new JavaTimeModule()); // Module for java.time classes like LocalDateTime

    static {
        // Create data directory if it doesn't exist
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    // User Management
    public static void saveUsers(List<User> users) {
        try {
            objectMapper.writeValue(new File(USERS_FILE), users);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
            e.printStackTrace(); // Print stack trace for detailed error
        }
    }

    public static List<User> loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists() || file.length() == 0) { // Check if file exists and is not empty
            System.out.println("Users file not found or empty. Loading default users.");
            return getDefaultUsers();
        }
        try {
            return objectMapper.readValue(file, new TypeReference<List<User>>() {});
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace(); // Print stack trace for detailed error
            return getDefaultUsers(); // Fallback to default if loading fails
        }
    }

    // Course Management
    public static void saveCourses(List<Course> courses) {
        try {
            objectMapper.writeValue(new File(COURSES_FILE), courses);
        } catch (IOException e) {
            System.err.println("Error saving courses: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static List<Course> loadCourses() {
        File file = new File(COURSES_FILE);
        if (!file.exists() || file.length() == 0) {
            System.out.println("Courses file not found or empty. Loading default courses.");
            return getDefaultCourses();
        }
        try {
            return objectMapper.readValue(file, new TypeReference<List<Course>>() {});
        } catch (IOException e) {
            System.err.println("Error loading courses: " + e.getMessage());
            e.printStackTrace();
            return getDefaultCourses();
        }
    }

    // Enrollment Management
    public static void saveEnrollments(List<Enrollment> enrollments) {
        try {
            objectMapper.writeValue(new File(ENROLLMENTS_FILE), enrollments);
        } catch (IOException e) {
            System.err.println("Error saving enrollments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static List<Enrollment> loadEnrollments() {
        File file = new File(ENROLLMENTS_FILE);
        if (!file.exists() || file.length() == 0) {
            System.out.println("Enrollments file not found or empty. Returning empty list.");
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(file, new TypeReference<List<Enrollment>>() {});
        } catch (IOException e) {
            System.err.println("Error loading enrollments: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Default Data
    private static List<User> getDefaultUsers() {
        List<User> users = new ArrayList<>();

        // Default Admin
        users.add(new User("admin", "admin123", User.Role.ADMIN, "System Administrator", "admin@university.edu"));

        // Default Students
        users.add(new User("john.doe", "student123", User.Role.STUDENT, "John Doe", "john.doe@student.edu", "Computer Science", "Fall 2024"));
        users.add(new User("jane.smith", "student123", User.Role.STUDENT, "Jane Smith", "jane.smith@student.edu", "Information Technology", "Fall 2024"));
        users.add(new User("mike.wilson", "student123", User.Role.STUDENT, "Mike Wilson", "mike.wilson@student.edu", "Software Engineering", "Spring 2024"));

        saveUsers(users); // Save default users as JSON
        return users;
    }

    private static List<Course> getDefaultCourses() {
        List<Course> courses = new ArrayList<>();

        courses.add(new Course("CS101", "Introduction to Programming", "Dr. Johnson", 3, "MWF 9:00-10:00", "Basic programming concepts using Java", 30));
        courses.add(new Course("CS201", "Data Structures", "Prof. Williams", 4, "TTh 11:00-12:30", "Advanced data structures and algorithms", 25));
        courses.add(new Course("CS301", "Database Systems", "Dr. Brown", 3, "MWF 2:00-3:00", "Database design and SQL programming", 20));
        courses.add(new Course("CS401", "Web Development", "Prof. Davis", 3, "TTh 3:30-5:00", "Modern web development technologies", 25));
        courses.add(new Course("CS501", "Software Engineering", "Dr. Miller", 4, "MWF 10:00-11:00", "Software development lifecycle and methodologies", 20));
        courses.add(new Course("CS601", "Machine Learning", "Prof. Wilson", 3, "TTh 1:00-2:30", "Introduction to machine learning algorithms", 15));

        saveCourses(courses); // Save default courses as JSON
        return courses;
    }

    // CSV Export Utilities (remains unchanged)
    public static void exportEnrollmentReportToCSV(String filename, List<String[]> reportData) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (String[] row : reportData) {
                writer.println(String.join(",", row));
            }
        }
    }
}
