package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.services.EnrollmentService;
import com.coursemanagement.utils.DataManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CourseManagementController implements Initializable {

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearSearchButton;
    @FXML private Button addCourseButton;
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseIdColumn;
    @FXML private TableColumn<Course, String> courseNameColumn;
    @FXML private TableColumn<Course, String> instructorColumn;
    @FXML private TableColumn<Course, Integer> creditsColumn;
    @FXML private TableColumn<Course, String> scheduleColumn;
    @FXML private TableColumn<Course, Integer> capacityColumn;
    @FXML private TableColumn<Course, Integer> enrolledColumn;
    @FXML private TableColumn<Course, String> statusColumn;
    @FXML private Button editCourseButton;
    @FXML private Button deleteCourseButton;
    @FXML private Button toggleStatusButton;
    @FXML private Button refreshButton;
    @FXML private Button backButton;

    private Stage primaryStage;
    private AuthenticationService authService;
    private EnrollmentService enrollmentService;
    private ObservableList<Course> courseData;
    private List<Course> allCourses;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();
        enrollmentService = EnrollmentService.getInstance();

        // Security check
        if (!authService.isAdmin()) {
            showAccessDenied();
            return;
        }

        setupTable();
        loadCourses();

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
        courseIdColumn.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        courseNameColumn.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        instructorColumn.setCellValueFactory(new PropertyValueFactory<>("instructor"));
        creditsColumn.setCellValueFactory(new PropertyValueFactory<>("credits"));
        scheduleColumn.setCellValueFactory(new PropertyValueFactory<>("schedule"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("maxCapacity"));

        // Custom cell factory for enrolled count
        enrolledColumn.setCellValueFactory(cellData -> {
            Course course = cellData.getValue();
            int enrolledCount = enrollmentService.getEnrollmentCount(course.getCourseId());
            return new javafx.beans.property.SimpleIntegerProperty(enrolledCount).asObject();
        });

        // Custom cell factory for status
        statusColumn.setCellValueFactory(cellData -> {
            Course course = cellData.getValue();
            String status = course.isActive() ? "Active" : "Inactive";
            return new javafx.beans.property.SimpleStringProperty(status);
        });

        // Row selection listener
        coursesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            editCourseButton.setDisable(!hasSelection);
            deleteCourseButton.setDisable(!hasSelection);
            toggleStatusButton.setDisable(!hasSelection);
        });

        // Initially disable action buttons
        editCourseButton.setDisable(true);
        deleteCourseButton.setDisable(true);
        toggleStatusButton.setDisable(true);
    }

    private void loadCourses() {
        allCourses = DataManager.loadCourses();
        courseData = FXCollections.observableArrayList(allCourses);
        coursesTable.setItems(courseData);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            handleClearSearch();
            return;
        }

        List<Course> filteredCourses = allCourses.stream()
                .filter(course ->
                        course.getCourseId().toLowerCase().contains(searchTerm) ||
                                course.getCourseName().toLowerCase().contains(searchTerm) ||
                                course.getInstructor().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());

        courseData.setAll(filteredCourses);
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        courseData.setAll(allCourses);
    }

    @FXML
    private void handleAddCourse() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("com/coursemanagement/course-form.fxml"));
            Parent root = loader.load();

            CourseFormController controller = loader.getController();
            controller.setParentController(this);
            controller.setMode(CourseFormController.Mode.ADD);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add New Course");
            dialogStage.setScene(new Scene(root, 600, 500));
            dialogStage.setResizable(false);
            dialogStage.initOwner(primaryStage);
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open course form");
        }
    }

    @FXML
    private void handleEditCourse() {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showWarning("Please select a course to edit");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("com/coursemanagement/course-form.fxml"));
            Parent root = loader.load();

            CourseFormController controller = loader.getController();
            controller.setParentController(this);
            controller.setMode(CourseFormController.Mode.EDIT);
            controller.setCourse(selectedCourse);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit Course");
            dialogStage.setScene(new Scene(root, 600, 500));
            dialogStage.setResizable(false);
            dialogStage.initOwner(primaryStage);
            dialogStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open course form");
        }
    }

    @FXML
    private void handleDeleteCourse() {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showWarning("Please select a course to delete");
            return;
        }

        // Check if course has enrollments
        int enrollmentCount = enrollmentService.getEnrollmentCount(selectedCourse.getCourseId());
        if (enrollmentCount > 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Cannot Delete Course");
            alert.setHeaderText("Course has active enrollments");
            alert.setContentText("This course has " + enrollmentCount + " enrolled students. Please remove all enrollments before deleting the course, or deactivate it instead.");
            alert.showAndWait();
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Course");
        confirmAlert.setHeaderText("Are you sure you want to delete this course?");
        confirmAlert.setContentText("Course: " + selectedCourse.getCourseName() + " (" + selectedCourse.getCourseId() + ")\n\nThis action cannot be undone.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            allCourses.remove(selectedCourse);
            DataManager.saveCourses(allCourses);
            loadCourses();

            showSuccess("Course deleted successfully");
        }
    }

    @FXML
    private void handleToggleStatus() {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showWarning("Please select a course to toggle status");
            return;
        }

        String action = selectedCourse.isActive() ? "deactivate" : "activate";
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Toggle Course Status");
        confirmAlert.setHeaderText("Are you sure you want to " + action + " this course?");
        confirmAlert.setContentText("Course: " + selectedCourse.getCourseName());

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            selectedCourse.setActive(!selectedCourse.isActive());
            DataManager.saveCourses(allCourses);
            coursesTable.refresh();

            showSuccess("Course status updated successfully");
        }
    }

    @FXML
    private void handleRefresh() {
        loadCourses();
        handleClearSearch();
        showSuccess("Course list refreshed");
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
        loadCourses();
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
