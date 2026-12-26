package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public class ViewManager {
    public static void switchView(String fxmlPath, String title, ActionEvent event) {
        try {
            URL resourceUrl = ViewManager.class.getResource(fxmlPath);
            if (resourceUrl == null) {
                System.err.println("Error: FXML file not found at path: " + fxmlPath);
                return;
            }

            Parent root = FXMLLoader.load(resourceUrl);
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.setMaximized(true);
                        stage.setTitle(title);
            stage.show();
            currentStage.hide();


        } catch (IOException e) {
            System.err.println("Failed to load FXML file: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
