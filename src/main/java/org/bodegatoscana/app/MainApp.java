package org.bodegatoscana.app;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        AppNavigator.setStage(stage);
        AppNavigator.showView("lista-view.fxml", "Bodega Toscana - Gestión de Pallets");
    }

    public static void main(String[] args) {
        launch(args);
    }
}