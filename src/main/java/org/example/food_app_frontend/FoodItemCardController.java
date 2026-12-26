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
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.food_app_frontend.exception.DifferentVendorException;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.model.ShoppingCart;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

public class FoodItemCardController {
    @FXML
    private ImageView foodImageView;
    @FXML
    private Label foodNameLabel;
    @FXML
    private Label foodDescriptionLabel;
    @FXML
    private Label priceLabel;
    private FoodItem currentFoodItem;
    private Restaurant currentRestaurant;


    public void setData(FoodItem foodItem, Restaurant restaurant) {
        this.currentFoodItem = foodItem;
        this.currentRestaurant = restaurant;
        foodNameLabel.setText(foodItem.getName());
        foodDescriptionLabel.setText(foodItem.getDescription());
        priceLabel.setText("قیمت: " + foodItem.getPrice() + " تومان");

        if (foodItem.getImageBase64() != null && !foodItem.getImageBase64().isEmpty()) {
            byte[] decodedBytes = Base64.getDecoder().decode(foodItem.getImageBase64());
            foodImageView.setImage(new Image(new ByteArrayInputStream(decodedBytes)));
        } else {
            String imagePath = "/images/default-food.png";
            Image defaultImage = new Image(getClass().getResource(imagePath).toExternalForm());
            foodImageView.setImage(defaultImage);
        }
    }

    @FXML
    void handleAddToCart(ActionEvent event) {
        if (currentFoodItem != null && currentRestaurant != null) {
            ShoppingCart cart = ShoppingCart.getInstance();
            try {
                cart.addItem(currentFoodItem, currentRestaurant);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("سبد خرید");
                alert.setContentText("به سبد خرید اضافه شد" + currentFoodItem.getName());
                alert.showAndWait();

            } catch (DifferentVendorException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("خطا");
                alert.setHeaderText(null);
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    void handleShowReviews(ActionEvent event) {
        if (currentFoodItem == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("item_reviews_page.fxml"));
            Parent root = loader.load();

            ItemReviewsPageController controller = loader.getController();
            controller.initData(currentFoodItem.getId());

            Stage stage = new Stage();
            stage.setTitle("نظرات برای " + currentFoodItem.getName());
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}