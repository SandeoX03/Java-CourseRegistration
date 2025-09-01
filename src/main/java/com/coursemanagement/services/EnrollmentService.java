package com.coursemanagement.services;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.Enrollment;
import com.coursemanagement.utils.DataManager;
import java.util.List;
import java.util.stream.Collectors;

public class EnrollmentService {
    private static EnrollmentService instance;

    private EnrollmentService() {}

    public static EnrollmentService getInstance() {
        if (instance == null) {
            instance = new EnrollmentService();
        }
        return instance;
    }

    public boolean enrollStudent(String studentUsername, String courseId) {
        List<Enrollment> enrollments = DataManager.loadEnrollments();

        // Check if already enrolled
        boolean alreadyEnrolled = enrollments.stream()
                .anyMatch(e -> e.getStudentUsername().equals(studentUsername) &&
                        e.getCourseId().equals(courseId) &&
                        "ENROLLED".equals(e.getStatus()));

        if (alreadyEnrolled) {
            return false;
        }

        // Check course capacity
        long currentEnrollments = enrollments.stream()
                .filter(e -> e.getCourseId().equals(courseId) && "ENROLLED".equals(e.getStatus()))
                .count();

        List<Course> courses = DataManager.loadCourses();
        Course course = courses.stream()
                .filter(c -> c.getCourseId().equals(courseId))
                .findFirst()
                .orElse(null);

        if (course != null && currentEnrollments >= course.getMaxCapacity()) {
            return false; // Course is full
        }

        // Add enrollment
        enrollments.add(new Enrollment(studentUsername, courseId));
        DataManager.saveEnrollments(enrollments);
        return true;
    }

    public boolean dropCourse(String studentUsername, String courseId) {
        List<Enrollment> enrollments = DataManager.loadEnrollments();

        boolean removed = enrollments.removeIf(e ->
                e.getStudentUsername().equals(studentUsername) &&
                        e.getCourseId().equals(courseId) &&
                        "ENROLLED".equals(e.getStatus()));

        if (removed) {
            DataManager.saveEnrollments(enrollments);
        }
        return removed;
    }

    public List<Course> getEnrolledCourses(String studentUsername) {
        List<Enrollment> enrollments = DataManager.loadEnrollments();
        List<Course> courses = DataManager.loadCourses();

        List<String> enrolledCourseIds = enrollments.stream()
                .filter(e -> e.getStudentUsername().equals(studentUsername) && "ENROLLED".equals(e.getStatus()))
                .map(Enrollment::getCourseId)
                .collect(Collectors.toList());

        return courses.stream()
                .filter(c -> enrolledCourseIds.contains(c.getCourseId()))
                .collect(Collectors.toList());
    }

    public List<Course> getAvailableCourses(String studentUsername) {
        List<Enrollment> enrollments = DataManager.loadEnrollments();
        List<Course> courses = DataManager.loadCourses();

        List<String> enrolledCourseIds = enrollments.stream()
                .filter(e -> e.getStudentUsername().equals(studentUsername) && "ENROLLED".equals(e.getStatus()))
                .map(Enrollment::getCourseId)
                .collect(Collectors.toList());

        return courses.stream()
                .filter(c -> c.isActive() && !enrolledCourseIds.contains(c.getCourseId()))
                .collect(Collectors.toList());
    }

    public int getEnrollmentCount(String courseId) {
        List<Enrollment> enrollments = DataManager.loadEnrollments();
        return (int) enrollments.stream()
                .filter(e -> e.getCourseId().equals(courseId) && "ENROLLED".equals(e.getStatus()))
                .count();
    }
}
