package com.coursemanagement.controllers;

import com.coursemanagement.models.Course;
import com.coursemanagement.models.Enrollment;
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
import javafx.scene.chart.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ReportsController implements Initializable {

    @FXML private ComboBox<String> chartTypeComboBox;
    @FXML private Button refreshButton;
    @FXML private Button exportButton;
    @FXML private Button backButton;
    @FXML private TabPane reportsTabPane;

    // Student Enrollments Tab
    @FXML private Tab studentEnrollmentTab;
    @FXML private PieChart studentPieChart;
    @FXML private BarChart<String, Number> studentBarChart;
    @FXML private CategoryAxis studentCategoryAxis;
    @FXML private NumberAxis studentNumberAxis;

    // Course Popularity Tab
    @FXML private Tab coursePopularityTab;
    @FXML private PieChart coursePieChart;
    @FXML private BarChart<String, Number> courseBarChart;
    @FXML private CategoryAxis courseCategoryAxis;
    @FXML private NumberAxis courseNumberAxis;

    // Overview Tab
    @FXML private Tab overviewTab;
    @FXML private Label totalStudentsLabel;
    @FXML private Label totalCoursesLabel;
    @FXML private Label totalEnrollmentsLabel;
    @FXML private Label averageRegistrationsLabel;
    @FXML private Label mostPopularCourseLabel;
    @FXML private Label leastPopularCourseLabel;

    private Stage primaryStage;
    private AuthenticationService authService;
    private List<User> allUsers;
    private List<Course> allCourses;
    private List<Enrollment> allEnrollments;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        authService = AuthenticationService.getInstance();

        // Security check
        if (!authService.isAdmin()) {
            showAccessDenied();
            return;
        }

        // Initialize chart type combo box
        chartTypeComboBox.setItems(FXCollections.observableArrayList("Pie Chart", "Bar Chart"));
        chartTypeComboBox.setValue("Pie Chart");

        loadData();
        updateAllCharts();
        updateOverviewStatistics();
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    private void loadData() {
        allUsers = DataManager.loadUsers();
        allCourses = DataManager.loadCourses();
        allEnrollments = DataManager.loadEnrollments();
    }

    @FXML
    private void handleChartTypeChange() {
        String selectedType = chartTypeComboBox.getValue();
        boolean showPieChart = "Pie Chart".equals(selectedType);

        // Toggle student charts
        studentPieChart.setVisible(showPieChart);
        studentBarChart.setVisible(!showPieChart);

        // Toggle course charts
        coursePieChart.setVisible(showPieChart);
        courseBarChart.setVisible(!showPieChart);
    }

    @FXML
    private void handleRefresh() {
        loadData();
        updateAllCharts();
        updateOverviewStatistics();

        showSuccess("Data Refreshed", "All charts and statistics have been refreshed with the latest data.");
    }

    private void updateAllCharts() {
        updateStudentEnrollmentCharts();
        updateCoursePopularityCharts();
    }

    private void updateStudentEnrollmentCharts() {
        Map<String, Integer> studentEnrollmentCounts = new HashMap<>();
        for (User user : allUsers) {
            if (user.isStudent()) {
                long count = allEnrollments.stream()
                        .filter(e -> e.getStudentUsername().equals(user.getUsername()) && "ENROLLED".equals(e.getStatus()))
                        .count();
                studentEnrollmentCounts.put(user.getFullName(), (int) count);
            }
        }

        // Pie Chart
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        studentEnrollmentCounts.forEach((studentName, count) -> {
            if (count > 0) {
                pieChartData.add(new PieChart.Data(studentName + " (" + count + ")", count));
            }
        });
        studentPieChart.setData(pieChartData);
        studentPieChart.setTitle("Courses Enrolled by Student");

        // Bar Chart
        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        barSeries.setName("Courses Enrolled");
        studentEnrollmentCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // Sort by student name
                .forEach(entry -> barSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));

        studentBarChart.getData().clear();
        studentBarChart.getData().add(barSeries);
        studentBarChart.setTitle("Courses Enrolled by Student");
    }

    private void updateCoursePopularityCharts() {
        Map<String, Integer> courseEnrollmentCounts = new HashMap<>();
        for (Course course : allCourses) {
            long count = allEnrollments.stream()
                    .filter(e -> e.getCourseId().equals(course.getCourseId()) && "ENROLLED".equals(e.getStatus()))
                    .count();
            courseEnrollmentCounts.put(course.getCourseName(), (int) count);
        }

        // Pie Chart
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        courseEnrollmentCounts.forEach((courseName, count) -> {
            if (count > 0) {
                pieChartData.add(new PieChart.Data(courseName + " (" + count + ")", count));
            }
        });
        coursePieChart.setData(pieChartData);
        coursePieChart.setTitle("Course Popularity (Number of Students)");

        // Bar Chart
        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        barSeries.setName("Students Enrolled");
        courseEnrollmentCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // Sort by course name
                .forEach(entry -> barSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));

        courseBarChart.getData().clear();
        courseBarChart.getData().add(barSeries);
        courseBarChart.setTitle("Course Popularity (Number of Students)");
    }

    private void updateOverviewStatistics() {
        long totalStudents = allUsers.stream().filter(User::isStudent).count();
        long totalCourses = allCourses.size();
        long totalEnrollments = allEnrollments.stream().filter(e -> "ENROLLED".equals(e.getStatus())).count();

        double averageRegistrations = totalStudents > 0 ? (double) totalEnrollments / totalStudents : 0.0;

        Map<String, Integer> coursePopularity = new HashMap<>();
        for (Course course : allCourses) {
            long count = allEnrollments.stream()
                    .filter(e -> e.getCourseId().equals(course.getCourseId()) && "ENROLLED".equals(e.getStatus()))
                    .count();
            coursePopularity.put(course.getCourseName(), (int) count);
        }

        String mostPopularCourse = "N/A";
        String leastPopularCourse = "N/A";

        if (!coursePopularity.isEmpty()) {
            Optional<Map.Entry<String, Integer>> maxEntry = coursePopularity.entrySet().stream()
                    .max(Map.Entry.comparingByValue());
            Optional<Map.Entry<String, Integer>> minEntry = coursePopularity.entrySet().stream()
                    .min(Map.Entry.comparingByValue());

            if (maxEntry.isPresent()) {
                mostPopularCourse = maxEntry.get().getKey() + " (" + maxEntry.get().getValue() + " students)";
            }
            if (minEntry.isPresent()) {
                leastPopularCourse = minEntry.get().getKey() + " (" + minEntry.get().getValue() + " students)";
            }
        }

        totalStudentsLabel.setText("Total Registered Students: " + totalStudents);
        totalCoursesLabel.setText("Total Available Courses: " + totalCourses);
        totalEnrollmentsLabel.setText("Total Enrollments: " + totalEnrollments);
        averageRegistrationsLabel.setText(String.format("Average Courses per Student: %.1f", averageRegistrations));
        mostPopularCourseLabel.setText("Most Popular Course: " + mostPopularCourse);
        leastPopularCourseLabel.setText("Least Popular Course: " + leastPopularCourse);
    }

    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Enrollment Report");
        fileChooser.setInitialFileName("enrollment_report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            try {
                List<String[]> reportData = generateEnrollmentReportData();
                DataManager.exportEnrollmentReportToCSV(file.getAbsolutePath(), reportData);
                showSuccess("Export Successful", "Enrollment report exported to:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                showError("Export Failed", "An error occurred while exporting the report: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private List<String[]> generateEnrollmentReportData() {
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"Report Generated On", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))});
        data.add(new String[]{""}); // Empty row for spacing

        // Overview
        data.add(new String[]{"OVERVIEW"});
        data.add(new String[]{"Total Registered Students", String.valueOf(allUsers.stream().filter(User::isStudent).count())});
        data.add(new String[]{"Total Available Courses", String.valueOf(allCourses.size())});
        data.add(new String[]{"Total Enrollments", String.valueOf(allEnrollments.stream().filter(e -> "ENROLLED".equals(e.getStatus())).count())});
        data.add(new String[]{""});

        // Student Enrollments
        data.add(new String[]{"STUDENT ENROLLMENTS"});
        data.add(new String[]{"Student Username", "Student Name", "Courses Enrolled"});
        for (User user : allUsers) {
            if (user.isStudent()) {
                long count = allEnrollments.stream()
                        .filter(e -> e.getStudentUsername().equals(user.getUsername()) && "ENROLLED".equals(e.getStatus()))
                        .count();
                data.add(new String[]{user.getUsername(), user.getFullName(), String.valueOf(count)});
            }
        }
        data.add(new String[]{""});

        // Course Popularity
        data.add(new String[]{"COURSE POPULARITY"});
        data.add(new String[]{"Course ID", "Course Name", "Instructor", "Students Enrolled"});
        for (Course course : allCourses) {
            long count = allEnrollments.stream()
                    .filter(e -> e.getCourseId().equals(course.getCourseId()) && "ENROLLED".equals(e.getStatus()))
                    .count();
            data.add(new String[]{course.getCourseId(), course.getCourseName(), course.getInstructor(), String.valueOf(count)});
        }

        return data;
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

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
