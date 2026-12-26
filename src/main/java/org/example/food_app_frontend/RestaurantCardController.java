package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import lombok.Setter;
import org.example.food_app_frontend.model.Restaurant;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.food_app_frontend.response.VendorMenuData;
import org.example.food_app_frontend.service.FavoritesService;
import org.example.food_app_frontend.service.VendorService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;

public class RestaurantCardController {
    private Restaurant currentRestaurant;
    @FXML
    private ImageView logoImageView;

    @FXML
    private Label nameLabel;

    @FXML
    private Label addressLabel;

    @FXML
    private Button favoriteButton;
    @FXML
    private ImageView favoriteIcon;

    private boolean isCurrentlyFavorite;
    @Setter
    private Runnable onFavoriteStateChanged;
    private final Image heartFilled = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/favorite.png")));
    private final Image heartOutline = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/no-favo.png")));


    public void setData(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        nameLabel.setText(restaurant.getName());
        addressLabel.setText(restaurant.getAddress());
        this.isCurrentlyFavorite = FavoritesService.getInstance().isFavorite(restaurant.getId());
        updateFavoriteButtonVisuals();
        if (restaurant.getLogoBase64() != null && !restaurant.getLogoBase64().isEmpty()) {
            try {
                byte[] decodedBytes = Base64.getDecoder().decode(restaurant.getLogoBase64());

                Image image = new Image(new ByteArrayInputStream(decodedBytes));
                logoImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error decoding Base64 image: " + e.getMessage());
                logoImageView.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/default-res.jpg")).toString()));
            }
        } else {
            String imagePath = "/images/default-res.jpg";
            Image defaultImage = new Image(getClass().getResource(imagePath).toExternalForm());
            logoImageView.setImage(defaultImage);
        }
    }

    @FXML
    void handleShowMenuClicked(ActionEvent event) {
        if (currentRestaurant == null) return;

        VendorService vendorService = new VendorService();
        VendorMenuData menuData = vendorService.getVendorDetails(currentRestaurant.getId());
        if (menuData != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurant_menu_page.fxml"));
                Parent root = loader.load();

                RestaurantMenuPageController menuController = loader.getController();
                menuController.initializePage(menuData);

                Stage stage = new Stage();
                stage.setTitle("منوی رستوران: " + currentRestaurant.getName());
                stage.setScene(new Scene(root, 1200, 800));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    void handleFavoriteClick(ActionEvent event) {
        if (currentRestaurant == null) return;

        if (isCurrentlyFavorite) {
            FavoritesService.getInstance().removeFavorite(currentRestaurant.getId());
        } else {
            FavoritesService.getInstance().addFavorite(currentRestaurant.getId());
        }
        isCurrentlyFavorite = !isCurrentlyFavorite;
        updateFavoriteButtonVisuals();
        if (onFavoriteStateChanged != null) {
            onFavoriteStateChanged.run();
        }
    }

    private void updateFavoriteButtonVisuals() {
        if (isCurrentlyFavorite) {
            favoriteIcon.setImage(heartFilled);

        } else {
            favoriteIcon.setImage(heartOutline);
        }
    }

}