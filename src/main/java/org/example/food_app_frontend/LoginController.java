package org.example.food_app_frontend;

import javafx.concurrent.Task;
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
import org.example.food_app_frontend.response.LoginResponse;
import org.example.food_app_frontend.service.AuthService;
import org.example.food_app_frontend.service.FavoritesService;
import org.example.food_app_frontend.util.AuthManager;

import java.io.IOException;
import java.util.Objects;

public class LoginController {

    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label resultLabel;


    @FXML
    private void handleLogin(ActionEvent event) {
        if (!validateFields()) {
            resultLabel.setText("لطفاً تمام فیلدها را پر کنید");
            resultLabel.setStyle("-fx-text-fill: red;");
            return;
        }
        Task<LoginResponse> loginTask = new Task<>() {
            @Override
            protected LoginResponse call() throws Exception {
                LoginResponse response = AuthService.loginUser(phoneField.getText(), passwordField.getText());
                if (response == null) {
                    throw new Exception("شماره تلفن یا رمز عبور اشتباه است.");
                }

                if ("BUYER".equalsIgnoreCase(response.getUser().getRole())) {
                    FavoritesService.getInstance().loadFavorites();
                }
                return response;
            }
        };

        loginTask.setOnSucceeded(e -> {
            LoginResponse loginResponse = loginTask.getValue();
            if (loginResponse != null) {
                String role = loginResponse.getUser().getRole();
                String fxmlFile = "";
                String pageTitle = "";

                if ("BUYER".equalsIgnoreCase(role)) {
                    fxmlFile = "buyer_dashboard.fxml";
                    pageTitle = "داشبورد خریدار";
                } else if ("COURIER".equalsIgnoreCase(role)) {
                    fxmlFile = "courier_dashboard.fxml";
                    pageTitle = "داشبورد پیک";
                } else if ("SELLER".equalsIgnoreCase(role)) {
                    fxmlFile = "SellerDashboardView.fxml";
                    pageTitle = "داشبورد فروشنده";
                } else if ("ADMIN".equalsIgnoreCase(role)) {
                    fxmlFile = "AdminDashboardView.fxml";
                    pageTitle = "داشبورد ادمین";
                } else {
                    resultLabel.setText("نقش کاربر نامشخص است.");
                    resultLabel.setStyle("-fx-text-fill: red;");
                    return;
                }

                ViewManager.switchView(fxmlFile, pageTitle, event);
            }
        });

        loginTask.setOnFailed(e -> {
            Throwable error = loginTask.getException();
            resultLabel.setText(error.getMessage());
            resultLabel.setStyle("-fx-text-fill: red;");
        });

        new Thread(loginTask).start();
    }

    private boolean validateFields() {
        return !phoneField.getText().isEmpty() && !passwordField.getText().isEmpty();
    }

    private void clearForm() {
        phoneField.clear();
        passwordField.clear();
    }

    @FXML
    private void onGoRegister(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("register.fxml")));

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