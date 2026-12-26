package org.example.food_app_frontend;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.service.FavoritesService;

import java.io.IOException;
import java.util.List;

public class FavoritePageController {
    @FXML
    private FlowPane restaurantFlowPane;

    @FXML
    public void initialize() {
        List<Restaurant> favRestaurants = FavoritesService.getInstance().getFavoriteRestaurants();

        displayFavoriteRestaurants(favRestaurants);
    }

    public void displayFavoriteRestaurants(List<Restaurant> favoriteRestaurants) {
        restaurantFlowPane.getChildren().clear();
        for (Restaurant restaurant : favoriteRestaurants) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurant_card.fxml"));
                VBox cardNode = loader.load();

                RestaurantCardController controller = loader.getController();
                controller.setData(restaurant);

                controller.setOnFavoriteStateChanged(() -> {
                    restaurantFlowPane.getChildren().remove(cardNode);
                });

                restaurantFlowPane.getChildren().add(cardNode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}