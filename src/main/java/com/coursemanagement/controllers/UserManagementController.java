package com.coursemanagement.controllers;

import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.utils.DataManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class UserManagementController implements Initializable {

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearSearchButton;
    @FXML private Button addUserButton;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> fullNameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, User.Role> roleColumn;
    @FXML private TableColumn<User, String> programColumn;
    @FXML private TableColumn<User, String> semesterColumn;
    @FXML private Button editUserButton;
    @FXML private Button deleteUserButton;
    @FXML private Button refreshButton;
    @FXML private Button backButton;

    private Stage primaryStage;
    private AuthenticationService authService;
    private ObservableList<User> userData;
    private List<User> allUsers;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();

        // Security check
        if (!authService.isAdmin()) {
            showAccessDenied();
            return;
        }

        setupTable();
        loadUsers();

        // Search functionality
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.isEmpty()) {
                handleClearSearch();
            }
        });
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void setupTable() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        programColumn.setCellValueFactory(new PropertyValueFactory<>("program"));
        semesterColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));

        // Row selection listener
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            editUserButton.setDisable(!hasSelection);
            deleteUserButton.setDisable(!hasSelection);
        });

        // Initially disable action buttons
        editUserButton.setDisable(true);
        deleteUserButton.setDisable(true);
    }

    private void loadUsers() {
        allUsers = DataManager.loadUsers();
        userData = FXCollections.observableArrayList(allUsers);
        usersTable.setItems(userData);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            handleClearSearch();
            return;
        }

        List<User> filteredUsers = allUsers.stream()
                .filter(user ->
                        user.getUsername().toLowerCase().contains(searchTerm) ||
                                user.getFullName().toLowerCase().contains(searchTerm) ||
                                user.getEmail().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());

        userData.setAll(filteredUsers);
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        userData.setAll(allUsers);
    }

    @FXML
    private void handleAddUser() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/user-form.fxml"));
            Parent root = loader.load();

            UserFormController controller = loader.getController();
            controller.setParentController(this);
            controller.setMode(UserFormController.Mode.ADD);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add New User");
            dialogStage.setScene(new Scene(root, 600, 600));
            dialogStage.setResizable(false);
            dialogStage.initOwner(primaryStage);
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open user form");
        }
    }

    @FXML
    private void handleEditUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showWarning("Please select a user to edit");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/user-form.fxml"));
            Parent root = loader.load();

            UserFormController controller = loader.getController();
            controller.setParentController(this);
            controller.setMode(UserFormController.Mode.EDIT);
            controller.setUser(selectedUser);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit User");
            dialogStage.setScene(new Scene(root, 600, 600));
            dialogStage.setResizable(false);
            dialogStage.initOwner(primaryStage);
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open user form");
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showWarning("Please select a user to delete");
            return;
        }

        if (selectedUser.getUsername().equals(authService.getCurrentUser().getUsername())) {
            showError("Cannot Delete Self");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete User");
        confirmAlert.setHeaderText("Are you sure you want to delete this user?");
        confirmAlert.setContentText("User: " + selectedUser.getFullName() + " (" + selectedUser.getUsername() + ")\n\nThis action cannot be undone.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            allUsers.remove(selectedUser);
            DataManager.saveUsers(allUsers);
            loadUsers();

            showSuccess("User deleted successfully");
        }
    }



    @FXML
    private void handleRefresh() {
        loadUsers();
        handleClearSearch();
        showSuccess("User list refreshed");
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/coursemanagement/admin-dashboard.fxml"));
            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1000, 700);
            primaryStage.setScene(scene);
            primaryStage.setTitle("Admin Dashboard");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to return to dashboard");
        }
    }

    public void refreshTable() {
        loadUsers();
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

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText("Action Required");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("Operation Completed");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
