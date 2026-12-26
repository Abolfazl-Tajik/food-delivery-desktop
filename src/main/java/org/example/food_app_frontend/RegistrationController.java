package org.example.food_app_frontend;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;

import javafx.scene.control.*;
import org.example.food_app_frontend.request.RegisterRequest;
import org.example.food_app_frontend.service.AuthService;

public class RegistrationController {
    @FXML private TextField usernameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private TextArea addressField;
    @FXML private Label resultLabel;

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("خریدار", "فروشنده", "پیک");
        roleComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleRegister() throws Exception {
        if (!validateFields()) {
            resultLabel.setText("لطفاً تمام فیلدها را پر کنید");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        RegisterRequest newRegisterRequest = new RegisterRequest(
                usernameField.getText(),
                phoneField.getText(),
                emailField.getText(),
                passwordField.getText(),
                roleComboBox.getValue(),
                addressField.getText()
        );

        String response = AuthService.registerUser(newRegisterRequest);

        if (AuthService.REGISTERED.equals(response)) {
            resultLabel.setText(response);
            resultLabel.setStyle("-fx-text-fill: green;");

            clearForm();
        } else {
            resultLabel.setText(response);
            resultLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private boolean validateFields() {
        return !usernameField.getText().isEmpty() &&
                !phoneField.getText().isEmpty() &&
                !emailField.getText().isEmpty() &&
                !passwordField.getText().isEmpty() &&
                !addressField.getText().isEmpty();
    }

    private void clearForm() {
        usernameField.clear();
        phoneField.clear();
        emailField.clear();
        passwordField.clear();
        addressField.clear();
        roleComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void onGoLogin(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("login.fxml")));

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            Scene scene = new Scene(root);
            stage.setScene(scene);
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            stage.setX(screenBounds.getMinX());
            stage.setY(screenBounds.getMinY());
            stage.setWidth(screenBounds.getWidth());
            stage.setHeight(screenBounds.getHeight());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}