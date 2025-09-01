package com.coursemanagement.controllers;

import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.services.EnrollmentService;
import com.coursemanagement.utils.DataManager;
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

public class AdminDashboardController implements Initializable {

    @FXML private Label welcomeLabel;
    @FXML private Label userInfoLabel;
    @FXML private Label totalStudentsLabel;
    @FXML private Label totalCoursesLabel;
    @FXML private Label totalEnrollmentsLabel;
    @FXML private Button courseManagementButton;
    @FXML private Button userManagementButton;
    @FXML private Button reportsButton;
    @FXML private Button logoutButton;

    private Stage primaryStage;
    private AuthenticationService authService;
    private EnrollmentService enrollmentService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();
        enrollmentService = EnrollmentService.getInstance();

        // Security check
        if (!authService.isAdmin()) {
            showAccessDenied();
            return;
        }

        updateUserInfo();
        updateSystemStats();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void updateUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName());
            userInfoLabel.setText("Administrator - System Management");
        }
    }

    private void updateSystemStats() {
        List<User> users = DataManager.loadUsers();
        long studentCount = users.stream().filter(User::isStudent).count();

        int courseCount = DataManager.loadCourses().size();
        int enrollmentCount = DataManager.loadEnrollments().size();

        totalStudentsLabel.setText("Students: " + studentCount);
        totalCoursesLabel.setText("Courses: " + courseCount);
        totalEnrollmentsLabel.setText("Enrollments: " + enrollmentCount);
    }

    @FXML
    private void handleCourseManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/course-management.fxml"));
            Parent root = loader.load();

            CourseManagementController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Course Management");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load course management screen");
        }
    }

    @FXML
    private void handleUserManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/user-management.fxml"));
            Parent root = loader.load();

            UserManagementController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setTitle("User Management");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load user management screen");
        }
    }

    @FXML
    private void handleReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/reports.fxml"));
            Parent root = loader.load();

            ReportsController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Reports & Analytics");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load reports screen");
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
