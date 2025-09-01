package com.coursemanagement.controllers;

import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private Stage primaryStage;
    private AuthenticationService authService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("LoginController initialized."); // Add this line
        authService = AuthenticationService.getInstance();

        // Initialize role combo box
        roleComboBox.setItems(FXCollections.observableArrayList("Student", "Admin"));
        roleComboBox.setValue("Student");

        // Enter key support
        passwordField.setOnAction(e -> handleLogin());

        // Clear error on input
        usernameField.textProperty().addListener((obs, oldText, newText) -> errorLabel.setText(""));
        passwordField.textProperty().addListener((obs, oldText, newText) -> errorLabel.setText(""));
    }

    public void showLoginScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/login.fxml"));
            loader.setController(this);
            Parent root = loader.load();

            Scene scene = new Scene(root, 800, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Student Course Management System - Login");
            primaryStage.show();
            System.out.println("Login screen displayed.");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load login screen");
            System.err.println("Error loading login screen: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogin() {
        System.out.println("Login button clicked.");
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String selectedRole = roleComboBox.getValue();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            System.out.println("Validation failed: username or password empty.");
            return;
        }

        // Authenticate user
        User user = authService.authenticate(username, password);

        if (user == null) {
            showError("Invalid username or password");
            passwordField.clear();
            System.out.println("Authentication failed: Invalid credentials.");
            return;
        }

        System.out.println("User authenticated: " + user.getUsername() + ", Role: " + user.getRole());

        // Check role match
        boolean roleMatches = (selectedRole.equals("Student") && user.isStudent()) ||
                (selectedRole.equals("Admin") && user.isAdmin());

        if (!roleMatches) {
            showError("Invalid role selected for this account");
            System.out.println("Role mismatch: Selected " + selectedRole + ", Actual " + user.getRole());
            return;
        }

        System.out.println("Role matched. Navigating to dashboard.");

        // Navigate to appropriate dashboard
        try {
            if (user.isStudent()) {
                showStudentDashboard();
                System.out.println("Attempting to show student dashboard.");
            } else if (user.isAdmin()) {
                showAdminDashboard();
                System.out.println("Attempting to show admin dashboard.");
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to load dashboard");
            System.err.println("Error loading dashboard: " + e.getMessage());
        }
    }

    private void showStudentDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/student-dashboard.fxml"));
        Parent root = loader.load();

        StudentDashboardController controller = loader.getController();
        controller.setPrimaryStage(primaryStage);

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Student Dashboard - " + authService.getCurrentUser().getFullName());
    }

    private void showAdminDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/admin-dashboard.fxml"));
        Parent root = loader.load();

        AdminDashboardController controller = loader.getController();
        controller.setPrimaryStage(primaryStage);

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Admin Dashboard - " + authService.getCurrentUser().getFullName());
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
    }
}
