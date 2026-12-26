package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.example.food_app_frontend.util.AuthManager;

import java.io.IOException;

public class AdminDashboardController {

    @FXML
    private BorderPane mainBorderPane;
    @FXML
    private StackPane contentArea;
    @FXML
    private Label lblAdminName;
    @FXML
    private Button btnUsers;
    @FXML
    private Button btnOrders;
    @FXML
    private Button btnTransactions;
    @FXML
    private Button btnCoupons;
    @FXML
    private Button btnLogout;

    @FXML
    public void initialize() {
        String adminName = AuthManager.getUserNameFromToken();
        if (adminName != null && !adminName.isEmpty()) {
            lblAdminName.setText("ادمین: " + adminName);
        } else {
            lblAdminName.setText("ادمین");
        }

        Platform.runLater(() -> {
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.setMinWidth(1024);
            stage.setMinHeight(768);
            stage.setMaximized(true);
        });
        handleUsersClick();
    }


    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load view: " + fxmlPath);
        }
    }


    @FXML
    private void handleUsersClick() {
        resetButtonStyles();
        btnUsers.getStyleClass().add("selected");
        loadView("AdminUserManagementView.fxml");
    }


    @FXML
    private void handleOrdersClick() {
        resetButtonStyles();
        btnOrders.getStyleClass().add("selected");
        loadView("AdminOrderManagementView.fxml");
    }


    @FXML
    private void handleTransactionsClick() {
        resetButtonStyles();
        btnTransactions.getStyleClass().add("selected");
        loadView("AdminTransactionManagementView.fxml");
    }


    @FXML
    private void handleCouponsClick() {
        resetButtonStyles();
        btnCoupons.getStyleClass().add("selected");
        loadView("AdminCouponManagementView.fxml");
    }


    @FXML
    private void handleLogoutClick() {
        AuthManager.logout();
        try {
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            Parent loginRoot = FXMLLoader.load(getClass().getResource("login.fxml"));
            stage.getScene().setRoot(loginRoot);
            stage.setMaximized(true);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load login view after logout.");
        }
    }

    private void resetButtonStyles() {
        btnUsers.getStyleClass().remove("selected");
        btnOrders.getStyleClass().remove("selected");
        btnTransactions.getStyleClass().remove("selected");
        btnCoupons.getStyleClass().remove("selected");
    }
}
