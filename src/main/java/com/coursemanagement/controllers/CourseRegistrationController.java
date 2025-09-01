package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.services.EnrollmentService;
import com.coursemanagement.utils.DataManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class CourseRegistrationController implements Initializable {

    @FXML private ScrollPane coursesScrollPane;
    @FXML private VBox coursesContainer;
    @FXML private Button registerButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;
    @FXML private Label noCoursesLabel;

    private Stage primaryStage;
    private AuthenticationService authService;
    private EnrollmentService enrollmentService;
    private User currentUser;
    private List<Course> availableCourses;
    private List<CheckBox> courseCheckBoxes;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();
        enrollmentService = EnrollmentService.getInstance();

        // Security check
        if (!authService.isStudent()) {
            showAccessDenied();
            return;
        }

        currentUser = authService.getCurrentUser();
        this.courseCheckBoxes = new ArrayList<>();
        populateCourses();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void populateCourses() {
        coursesContainer.getChildren().clear();
        courseCheckBoxes.clear();

        availableCourses = enrollmentService.getAvailableCourses(currentUser.getUsername());

        if (availableCourses.isEmpty()) {
            noCoursesLabel.setVisible(true);
            registerButton.setDisable(true);
            clearButton.setDisable(true);
            return;
        } else {
            noCoursesLabel.setVisible(false);
            registerButton.setDisable(false);
            clearButton.setDisable(false);
        }

        for (Course course : availableCourses) {
            VBox courseBox = new VBox(5);
            courseBox.setPadding(new Insets(15));
            courseBox.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-border-color: #dee2e6; -fx-border-radius: 8;");

            CheckBox courseCheckBox = new CheckBox();
            courseCheckBox.setUserData(course);
            courseCheckBox.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            courseCheckBox.setText(course.getCourseName() + " (" + course.getCourseId() + ")");
            courseCheckBoxes.add(courseCheckBox);

            Label courseDetails = new Label(String.format(
                    "Instructor: %s | Credits: %d | Schedule: %s | Capacity: %d/%d",
                    course.getInstructor(), course.getCredits(), course.getSchedule(),
                    enrollmentService.getEnrollmentCount(course.getCourseId()), course.getMaxCapacity()
            ));
            courseDetails.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
            courseDetails.setStyle("-fx-text-fill: #6c757d;");

            Label courseDescription = new Label("Description: " + course.getDescription());
            courseDescription.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
            courseDescription.setStyle("-fx-text-fill: #6c757d;");
            courseDescription.setWrapText(true);

            courseBox.getChildren().addAll(courseCheckBox, courseDetails, courseDescription);
            coursesContainer.getChildren().add(courseBox);
        }
    }

    @FXML
    private void handleRegister() {
        List<Course> selectedCourses = new ArrayList<>();

        for (CheckBox checkBox : courseCheckBoxes) {
            if (checkBox.isSelected()) {
                selectedCourses.add((Course) checkBox.getUserData());
            }
        }

        if (selectedCourses.isEmpty()) {
            showWarning("No courses selected", "Please select at least one course to register.");
            return;
        }

        int successfulRegistrations = 0;
        for (Course course : selectedCourses) {
            if (enrollmentService.enrollStudent(currentUser.getUsername(), course.getCourseId())) {
                successfulRegistrations++;
            } else {
                showWarning("Registration Failed", "Could not register for " + course.getCourseName() + ". It might be full or you are already enrolled.");
            }
        }

        if (successfulRegistrations > 0) {
            showSuccess("Registration Successful", String.format("You have successfully registered for %d course(s).", successfulRegistrations));
            populateCourses(); // Refresh the list of available courses
        } else {
            showError("No Courses Registered", "No new courses were registered. Please check if courses are full or already registered.");
        }
    }

    @FXML
    private void handleClearSelection() {
        for (CheckBox checkBox : courseCheckBoxes) {
            checkBox.setSelected(false);
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/student-dashboard.fxml"));
            Parent root = loader.load();

            StudentDashboardController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Student Dashboard - " + currentUser.getFullName());
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to return to dashboard");
        }
    }

    private void showError(String failedToReturnToDashboard) {
    }

    private void showAccessDenied() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Access Denied");
        alert.setHeaderText("Unauthorized Access");
        alert.setContentText("You do not have permission to access this area.");
        alert.showAndWait();

        authService.logout();
        LoginController loginController = new LoginController();
        loginController.showLoginScreen(primaryStage);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
