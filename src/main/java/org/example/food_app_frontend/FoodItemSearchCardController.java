package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.example.food_app_frontend.exception.DifferentVendorException;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.model.ShoppingCart;
import org.example.food_app_frontend.response.VendorMenuData;
import org.example.food_app_frontend.service.VendorService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

public class FoodItemSearchCardController {
    @FXML private ImageView foodImageView;
    @FXML private Label foodNameLabel;
    @FXML private Label foodDescriptionLabel;
    @FXML private Label priceLabel;
    @FXML private Label RestaurantNameLabel;
    private FoodItem currentFoodItem;
    private String vendorName;
    private long vendorId;

    public void setData(FoodItem foodItem,String vendorName,long vendorId) {
        this.vendorName = vendorName;
        this.vendorId = vendorId;
        this.currentFoodItem = foodItem;
        foodNameLabel.setText(foodItem.getName());
        foodDescriptionLabel.setText(foodItem.getDescription());
        priceLabel.setText("قیمت: " + foodItem.getPrice() + " تومان");
        RestaurantNameLabel.setText(vendorName);
        if (foodItem.getImageBase64() != null && !foodItem.getImageBase64().isEmpty()) {
            byte[] decodedBytes = Base64.getDecoder().decode(foodItem.getImageBase64());
            foodImageView.setImage(new Image(new ByteArrayInputStream(decodedBytes)));
        }
        else {
            String imagePath = "/images/default-food.png";
            Image defaultImage = new Image(getClass().getResource(imagePath).toExternalForm());
            foodImageView.setImage(defaultImage);
        }
    }

    @FXML
    void handleGoToMenu(ActionEvent event) {
        VendorService vendorService = new VendorService();
        VendorMenuData menuData = vendorService.getVendorDetails(vendorId);

        if (menuData != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurant_menu_page.fxml"));
                Parent root = loader.load();

                RestaurantMenuPageController menuController = loader.getController();
                menuController.initializePage(menuData);

                Stage stage = new Stage();
                stage.setTitle("منوی رستوران: " + vendorName);
                stage.setScene(new Scene(root, 1200, 800));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}