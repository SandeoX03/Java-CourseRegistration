package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.services.EnrollmentService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class StudentDashboardController implements Initializable {

    @FXML private Label welcomeLabel;
    @FXML private Label userInfoLabel;
    @FXML private Label enrolledCoursesLabel;
    @FXML private Label totalCreditsLabel;
    @FXML private Button profileButton;
    @FXML private Button registerButton;
    @FXML private Button viewCoursesButton;
    @FXML private Button logoutButton;

    private Stage primaryStage;
    private AuthenticationService authService;
    private EnrollmentService enrollmentService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();
        enrollmentService = EnrollmentService.getInstance();

        // Security check
        if (!authService.isStudent()) {
            showAccessDenied();
            return;
        }

        updateUserInfo();
        updateStats();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void updateUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName() + "!");
            userInfoLabel.setText(currentUser.getProgram() + " - " + currentUser.getSemester());
        }
    }

    private void updateStats() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            List<Course> enrolledCourses = enrollmentService.getEnrolledCourses(currentUser.getUsername());
            int totalCredits = enrolledCourses.stream().mapToInt(Course::getCredits).sum();

            enrolledCoursesLabel.setText("Enrolled: " + enrolledCourses.size() + " courses");
            totalCreditsLabel.setText("Total Credits: " + totalCredits);
        }
    }

    @FXML
    private void handleProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/student-profile.fxml"));
            Parent root = loader.load();

            StudentProfileController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 800, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Student Profile");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load profile screen");
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/course-registration.fxml"));
            Parent root = loader.load();

            CourseRegistrationController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Course Registration");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load course registration screen");
        }
    }

    @FXML
    private void handleViewCourses() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/enrolled-courses.fxml"));
            Parent root = loader.load();

            EnrolledCoursesController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("My Enrolled Courses");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load enrolled courses screen");
        }
    }

    @FXML
    private void handleLogout() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Logout Confirmation");
        confirmAlert.setHeaderText("Are you sure you want to logout?");
        confirmAlert.setContentText("You will be redirected to the login screen.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            authService.logout();

            try {
                LoginController loginController = new LoginController();
                loginController.showLoginScreen(primaryStage);
            } catch (Exception e) {
                e.printStackTrace();
                primaryStage.close();
            }
        }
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

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("An error occurred");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
