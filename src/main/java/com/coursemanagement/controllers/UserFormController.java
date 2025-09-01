package com.coursemanagement.controllers;

import com.coursemanagement.models.User;
import com.coursemanagement.utils.DataManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class UserFormController implements Initializable {

    public enum Mode { ADD, EDIT }

    @FXML private Label formTitle;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<User.Role> roleComboBox;
    @FXML private TextField programField;
    @FXML private TextField semesterField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;

    private UserManagementController parentController;
    private Mode currentMode;
    private User userToEdit;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.setItems(FXCollections.observableArrayList(User.Role.values()));
        roleComboBox.setValue(User.Role.STUDENT); // Default role

        // Listener to show/hide student-specific fields
        roleComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isStudent = (newVal == User.Role.STUDENT);
            programField.setVisible(isStudent);
            programField.setManaged(isStudent);
            semesterField.setVisible(isStudent);
            semesterField.setManaged(isStudent);
        });

        // Initially hide student fields if default is not student
        boolean isStudent = (roleComboBox.getValue() == User.Role.STUDENT);
        programField.setVisible(isStudent);
        programField.setManaged(isStudent);
        semesterField.setVisible(isStudent);
        semesterField.setManaged(isStudent);
    }

    public void setParentController(UserManagementController parentController) {
        this.parentController = parentController;
    }

    public void setMode(Mode mode) {
        this.currentMode = mode;
        if (mode == Mode.ADD) {
            formTitle.setText("Add New User");
            usernameField.setEditable(true);
        } else { // EDIT mode
            formTitle.setText("Edit User");
            usernameField.setEditable(false); // Username cannot be changed
            passwordField.setPromptText("Leave blank to keep current password");
        }
    }

    public void setUser(User user) {
        this.userToEdit = user;
        if (user != null) {
            usernameField.setText(user.getUsername());
            fullNameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            roleComboBox.setValue(user.getRole());
            programField.setText(user.getProgram());
            semesterField.setText(user.getSemester());
        }
    }

    @FXML
    private void handleSave() {
        // Input validation
        if (usernameField.getText().trim().isEmpty() || fullNameField.getText().trim().isEmpty() ||
                emailField.getText().trim().isEmpty() || roleComboBox.getValue() == null) {

            statusLabel.setText("Username, Full Name, Email, and Role are required!");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        if (roleComboBox.getValue() == User.Role.STUDENT &&
                (programField.getText().trim().isEmpty() || semesterField.getText().trim().isEmpty())) {
            statusLabel.setText("Program and Semester are required for students!");
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        List<User> users = DataManager.loadUsers();

        if (currentMode == Mode.ADD) {
            // Check for duplicate username
            if (users.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(usernameField.getText().trim()))) {
                statusLabel.setText("Username already exists!");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            if (passwordField.getText().isEmpty()) {
                statusLabel.setText("Password is required for new users!");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                return;
            }

            User newUser = new User(
                    usernameField.getText().trim(),
                    passwordField.getText(),
                    roleComboBox.getValue(),
                    fullNameField.getText().trim(),
                    emailField.getText().trim(),
                    programField.getText().trim(),
                    semesterField.getText().trim()
            );
            users.add(newUser);
            statusLabel.setText("User added successfully!");
            statusLabel.setStyle("-fx-text-fill: #27ae60;");
        } else { // EDIT mode
            if (userToEdit != null) {
                userToEdit.setFullName(fullNameField.getText().trim());
                userToEdit.setEmail(emailField.getText().trim());
                userToEdit.setRole(roleComboBox.getValue());
                userToEdit.setProgram(programField.getText().trim());
                userToEdit.setSemester(semesterField.getText().trim());

                if (!passwordField.getText().isEmpty()) {
                    userToEdit.setPassword(passwordField.getText());
                }
                statusLabel.setText("User updated successfully!");
                statusLabel.setStyle("-fx-text-fill: #27ae60;");
            }
        }

        DataManager.saveUsers(users);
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
