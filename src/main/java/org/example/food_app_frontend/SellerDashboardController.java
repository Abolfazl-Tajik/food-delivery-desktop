package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.food_app_frontend.service.ProfileService;
import org.example.food_app_frontend.util.AuthManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SellerDashboardController {

    @FXML
    private BorderPane mainBorderPane;
    @FXML
    private StackPane contentArea;
    @FXML
    private Label lblSellerName;
    @FXML
    private Button btnMyRestaurants;
    @FXML
    private Button btnFoodItems;
    @FXML
    private Button btnMenus;
    @FXML
    private Button btnOrders;
    @FXML
    private Button btnProfile;
    @FXML
    private Button btnLogout;
    private final ProfileService profileService = new ProfileService();

    @FXML
    public void initialize() {
        String sellerName = AuthManager.getUserNameFromToken();
        if (sellerName != null && !sellerName.isEmpty()) {
            lblSellerName.setText("فروشنده: " + sellerName);
        } else {
            lblSellerName.setText("فروشنده");
        }

        Platform.runLater(() -> {
            Stage stage = (Stage) mainBorderPane.getScene().getWindow();
            stage.setMinWidth(1024);
            stage.setMinHeight(768);
            stage.setMaximized(true);
        });
        handleMyRestaurantsClick();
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
    private void handleMyRestaurantsClick() {
        resetButtonStyles();
        btnMyRestaurants.getStyleClass().add("selected");
        loadView("SellerRestaurantManagementView.fxml");
    }


    @FXML
    private void handleFoodItemsClick() {
        resetButtonStyles();
        btnFoodItems.getStyleClass().add("selected");
        loadView("SellerFoodItemManagementView.fxml");
    }


    @FXML
    private void handleMenusClick() {
        resetButtonStyles();
        btnMenus.getStyleClass().add("selected");
        loadView("SellerMenuManagementView.fxml");
    }


    @FXML
    private void handleOrdersClick() {
        resetButtonStyles();
        btnOrders.getStyleClass().add("selected");
        loadView("SellerOrderManagementView.fxml");
    }


    @FXML
    void handleShowProfileClicked(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("profile.fxml")));
            Stage stage = new Stage();
            stage.setTitle("پروفایل کاربری");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load profile view.");
        }
    }


    @FXML
    private void handleLogoutClick() {

        AuthManager.logout();
        try {
            List<Window> openStages = new ArrayList<>(Stage.getWindows());
            for (Window window : openStages) {
                window.hide();
            }
            String fxmlPath = "login.fxml";
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Stage stage = new Stage();
            stage.setTitle("ورود به سیستم");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
        profileService.logoutUser();

    }

    private void resetButtonStyles() {
        btnMyRestaurants.getStyleClass().remove("selected");
        btnFoodItems.getStyleClass().remove("selected");
        btnMenus.getStyleClass().remove("selected");
        btnOrders.getStyleClass().remove("selected");
        btnProfile.getStyleClass().remove("selected");
    }
}