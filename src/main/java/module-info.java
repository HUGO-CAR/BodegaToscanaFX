module org.bodegatoscana {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.bodegatoscana.app to javafx.fxml;
    opens org.bodegatoscana.controller to javafx.fxml;
    opens org.bodegatoscana.model to javafx.base;

    exports org.bodegatoscana.app;
    exports org.bodegatoscana.controller;
    exports org.bodegatoscana.model;
    exports org.bodegatoscana.dao;
    exports org.bodegatoscana.repository;
}