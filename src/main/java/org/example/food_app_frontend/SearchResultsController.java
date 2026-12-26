package org.example.food_app_frontend;

import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class SearchResultsController {

    @FXML
    private FlowPane restaurantFlowPane;

    public void populateRestaurantResults(List<Restaurant> restaurants) {
        restaurantFlowPane.getChildren().clear();

        for (Restaurant restaurant : restaurants) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurant_card.fxml"));
                VBox cardBox = loader.load();
                RestaurantCardController cardController = loader.getController();
                cardController.setData(restaurant);
                restaurantFlowPane.getChildren().add(cardBox);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void populateItemResults(List<FoodItem> foodList) {
        restaurantFlowPane.getChildren().clear();
        for (FoodItem foodItem : foodList) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("food_item_search_card.fxml"));
                VBox cardBox = loader.load();
                FoodItemSearchCardController cardController = loader.getController();
                cardController.setData(foodItem, foodItem.getVendorName(), foodItem.getVendorId());
                restaurantFlowPane.getChildren().add(cardBox);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}