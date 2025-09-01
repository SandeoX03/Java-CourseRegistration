package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.User;
import com.coursemanagement.services.AuthenticationService;
import com.coursemanagement.services.EnrollmentService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class EnrolledCoursesController implements Initializable {

    @FXML private Label countLabel;
    @FXML private TableView<Course> coursesTable;
    @FXML private TableColumn<Course, String> courseIdColumn;
    @FXML private TableColumn<Course, String> courseNameColumn;
    @FXML private TableColumn<Course, String> instructorColumn;
    @FXML private TableColumn<Course, Integer> creditsColumn;
    @FXML private TableColumn<Course, String> scheduleColumn;
    @FXML private TableColumn<Course, String> descriptionColumn;
    @FXML private Label noCoursesLabel;
    @FXML private Button dropCourseButton;
    @FXML private Button refreshButton;
    @FXML private Button backButton;

    private Stage primaryStage;
    private AuthenticationService authService;
    private EnrollmentService enrollmentService;
    private User currentUser;
    private ObservableList<Course> enrolledCourseData;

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
        setupTable();
        loadEnrolledCourses();

        // Disable drop button if no course is selected
        coursesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            dropCourseButton.setDisable(newSelection == null);
        });
        dropCourseButton.setDisable(true); // Initially disabled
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
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    }

    private void loadEnrolledCourses() {
        List<Course> courses = enrollmentService.getEnrolledCourses(currentUser.getUsername());
        enrolledCourseData = FXCollections.observableArrayList(courses);
        coursesTable.setItems(enrolledCourseData);

        countLabel.setText("Total Enrolled Courses: " + courses.size());
        noCoursesLabel.setVisible(courses.isEmpty());
        coursesTable.setVisible(!courses.isEmpty());
    }

    @FXML
    private void handleDropCourse() {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse == null) {
            showWarning("No Course Selected", "Please select a course to drop.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Drop Course");
        confirmAlert.setHeaderText("Are you sure you want to drop this course?");
        confirmAlert.setContentText("Course: " + selectedCourse.getCourseName() + " (" + selectedCourse.getCourseId() + ")");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (enrollmentService.dropCourse(currentUser.getUsername(), selectedCourse.getCourseId())) {
                showSuccess("Course Dropped", "You have successfully dropped " + selectedCourse.getCourseName() + ".");
                loadEnrolledCourses(); // Refresh the table
            } else {
                showError("Drop Failed", "Failed to drop the course. Please try again.");
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadEnrolledCourses();
        showSuccess("Course list refreshed", "Your enrolled courses have been updated.");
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
            showError("Failed to return to dashboard", "An error occurred while loading the dashboard.");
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
