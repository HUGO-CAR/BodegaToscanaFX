package org.bodegatoscana.app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class AppNavigator {
    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void showView(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(AppNavigator.class.getResource("/view/" + fxmlFile));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            if (AppNavigator.class.getResource("/view/styles.css") != null) {
                scene.getStylesheets().add(AppNavigator.class.getResource("/view/styles.css").toExternalForm());
            }
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar la vista: " + fxmlFile, e);
        }
    }

    public static <T> void showViewWithController(String fxmlFile, String title, Consumer<T> controllerSetup) {
        try {
            FXMLLoader loader = new FXMLLoader(AppNavigator.class.getResource("/view/" + fxmlFile));
            Parent root = loader.load();
            T controller = loader.getController();
            if (controllerSetup != null && controller != null) {
                controllerSetup.accept(controller);
            }
            Scene scene = new Scene(root);
            if (AppNavigator.class.getResource("/view/styles.css") != null) {
                scene.getStylesheets().add(AppNavigator.class.getResource("/view/styles.css").toExternalForm());
            }
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar la vista: " + fxmlFile, e);
        }
    }
}