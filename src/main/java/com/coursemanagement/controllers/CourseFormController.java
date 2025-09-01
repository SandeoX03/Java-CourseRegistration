package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.utils.DataManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CourseFormController implements Initializable {

    public enum Mode { ADD, EDIT }

    @FXML private Label formTitle;
    @FXML private TextField courseIdField;
    @FXML private TextField courseNameField;
    @FXML private TextField instructorField;
    @FXML private TextField creditsField;
    @FXML private TextField scheduleField;
    @FXML private TextField capacityField;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;

    private CourseManagementController parentController;
    private Mode currentMode;
    private Course courseToEdit;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Force numeric input for credits and capacity
        creditsField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                creditsField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        capacityField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                capacityField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }

    public void setParentController(CourseManagementController parentController) {
        this.parentController = parentController;
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        if (mode == Mode.ADD) {
            formTitle.setText("Add New Course");
            courseIdField.setEditable(true);
        } else { // EDIT mode
            formTitle.setText("Edit Course");
            courseIdField.setEditable(false); // Course ID cannot be changed
        }
    }

    public void setCourse(Course course) {
        this.courseToEdit = course;
        if (course != null) {
            courseIdField.setText(course.getCourseId());
            courseNameField.setText(course.getCourseName());
            instructorField.setText(course.getInstructor());
            creditsField.setText(String.valueOf(course.getCredits()));
            scheduleField.setText(course.getSchedule());
            capacityField.setText(String.valueOf(course.getMaxCapacity()));
            descriptionArea.setText(course.getDescription());
        }
    }

    @FXML
    private void handleSave() {
        // Input validation
        if (courseIdField.getText().trim().isEmpty() || courseNameField.getText().trim().isEmpty() ||
                instructorField.getText().trim().isEmpty() || creditsField.getText().trim().isEmpty() ||
                scheduleField.getText().trim().isEmpty() || capacityField.getText().trim().isEmpty() ||
                descriptionArea.getText().trim().isEmpty()) {

            statusLabel.setText("All fields are required!");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        int credits;
        int capacity;
        try {
            credits = Integer.parseInt(creditsField.getText().trim());
            capacity = Integer.parseInt(capacityField.getText().trim());
            if (credits <= 0 || capacity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            statusLabel.setText("Credits and Capacity must be positive numbers!");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        List<Course> courses = DataManager.loadCourses();

        if (currentMode == Mode.ADD) {
            // Check for duplicate Course ID
            if (courses.stream().anyMatch(c -> c.getCourseId().equalsIgnoreCase(courseIdField.getText().trim()))) {
                statusLabel.setText("Course ID already exists!");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }
            Course newCourse = new Course(
                    courseIdField.getText().trim().toUpperCase(),
                    courseNameField.getText().trim(),
                    instructorField.getText().trim(),
                    credits,
                    scheduleField.getText().trim(),
                    descriptionArea.getText().trim(),
                    capacity
            );
            courses.add(newCourse);
            statusLabel.setText("Course added successfully!");
            statusLabel.setStyle("-fx-text-fill: #27ae60;");
        } else { // EDIT mode
            if (courseToEdit != null) {
                courseToEdit.setCourseName(courseNameField.getText().trim());
                courseToEdit.setInstructor(instructorField.getText().trim());
                courseToEdit.setCredits(credits);
                courseToEdit.setSchedule(scheduleField.getText().trim());
                courseToEdit.setMaxCapacity(capacity);
                courseToEdit.setDescription(descriptionArea.getText().trim());
                statusLabel.setText("Course updated successfully!");
                statusLabel.setStyle("-fx-text-fill: #27ae60;");
            }
        }

        DataManager.saveCourses(courses);
        parentController.refreshTable(); // Refresh the table in the parent view

        // Close the dialog after a short delay
        new Thread(() -> {
            try {
                Thread.sleep(1000); // Wait for 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            javafx.application.Platform.runLater(() -> {
                ((Stage) saveButton.getScene().getWindow()).close();
            });
        }).start();
    }

    @FXML
    private void handleCancel() {
        ((Stage) cancelButton.getScene().getWindow()).close();
    }
}
