/**
 * UI module for e-Signer.
 *
 * JavaFX-based user interface containing controllers, views (FXML),
 * styling (CSS), and the application entry point.
 *
 * Depends on e-signer-core for all business logic.
 */
module com.company.esigner.ui {
    // Module dependencies
    requires com.company.esigner.core;

    // Core Java modules
    requires java.base;
    requires java.logging;

    // JavaFX modules
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.swing;

    // Third-party dependencies
    requires org.apache.pdfbox;
    requires org.apache.commons.lang3;
    requires org.slf4j;
    requires ch.qos.logback.core;
    requires ch.qos.logback.classic;

    // Exports for the main application entry point
    exports com.company.esigner.ui.application;
    exports com.company.esigner.ui.controller;
    exports com.company.esigner.ui.view;

    // Open packages for FXML reflection
    opens com.company.esigner.ui.application to javafx.fxml;
    opens com.company.esigner.ui.controller to javafx.fxml;
    opens com.company.esigner.ui.view to javafx.fxml;
}
