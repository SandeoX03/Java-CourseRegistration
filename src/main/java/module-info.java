module coursemanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires com.fasterxml.jackson.databind; // Added for JSON processing
    requires com.fasterxml.jackson.datatype.jsr310; // Added for LocalDateTime support

    exports com.coursemanagement;
    exports com.coursemanagement.models;
    exports com.coursemanagement.services;
    exports com.coursemanagement.utils;
    opens com.coursemanagement.controllers to javafx.fxml;
}
