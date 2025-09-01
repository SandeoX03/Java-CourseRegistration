package com.coursemanagement.controllers;

import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.utils.DataManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class StudentProfileController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField programField;
    @FXML private TextField semesterField;
    @FXML private Button editButton;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button backButton;
    @FXML private Label statusLabel;

    private Stage primaryStage;
    private AuthenticationService authService;
    private User currentUser;
    private boolean isEditing = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();

        // Security check
        if (!authService.isStudent()) {
            showAccessDenied();
            return;
        }

        currentUser = authService.getCurrentUser();
        populateFields();
        resetEditMode();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void populateFields() {
        if (currentUser != null) {
            usernameField.setText(currentUser.getUsername());
            fullNameField.setText(currentUser.getFullName());
            emailField.setText(currentUser.getEmail());
            programField.setText(currentUser.getProgram());
            semesterField.setText(currentUser.getSemester());
        }
    }

    private void resetEditMode() {
        isEditing = false;
        fullNameField.setEditable(false);
        emailField.setEditable(false);
        programField.setEditable(false);
        semesterField.setEditable(false);

        editButton.setVisible(true);
        saveButton.setVisible(false);
        cancelButton.setVisible(false);

        // Reset field styles
        String normalStyle = "-fx-padding: 10; -fx-background-color: #f0f0f0; -fx-border-color: #ddd; -fx-border-radius: 5;";
        fullNameField.setStyle(normalStyle);
        emailField.setStyle(normalStyle);
        programField.setStyle(normalStyle);
        semesterField.setStyle(normalStyle);

        statusLabel.setText("");
    }

    @FXML
    private void handleEdit() {
        isEditing = true;
        fullNameField.setEditable(true);
        emailField.setEditable(true);
        programField.setEditable(true);
        semesterField.setEditable(true);

        editButton.setVisible(false);
        saveButton.setVisible(true);
        cancelButton.setVisible(true);

        // Style editable fields
        String editableStyle = "-fx-padding: 10; -fx-background-color: #fff3cd; -fx-border-color: #ffc107; -fx-border-width: 2; -fx-border-radius: 5;";
        fullNameField.setStyle(editableStyle);
        emailField.setStyle(editableStyle);
        programField.setStyle(editableStyle);
        semesterField.setStyle(editableStyle);
    }

    @FXML
    private void handleSave() {
        // Validate input
        if (fullNameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty() ||
                programField.getText().trim().isEmpty() || semesterField.getText().trim().isEmpty()) {

            statusLabel.setText("All fields are required!");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        // Update student information
        currentUser.setFullName(fullNameField.getText().trim());
        currentUser.setEmail(emailField.getText().trim());
        currentUser.setProgram(programField.getText().trim());
        currentUser.setSemester(semesterField.getText().trim());

        // Save to file
        List<User> users = DataManager.loadUsers();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(currentUser.getUsername())) {
                users.set(i, currentUser);
                break;
            }
        }
        DataManager.saveUsers(users);

        resetEditMode();
        statusLabel.setText("Profile updated successfully!");
        statusLabel.setStyle("-fx-text-fill: #27ae60;");
    }

    @FXML
    private void handleCancel() {
        populateFields(); // Reset to original values
        resetEditMode();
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
