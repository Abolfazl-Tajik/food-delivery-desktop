package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.service.BuyerService;
import org.example.food_app_frontend.service.FavoritesService;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class BuyerDashboardController {

    @FXML
    private TextField searchTextField;

    @FXML
    private Button searchItemButton;
    @FXML
    private Button searchRestaurantButton;

    @FXML
    private HBox keywordsHBox;
    @FXML
    private FlowPane suggestedRestaurantsPane;

    private final BuyerService buyerService = new BuyerService();

    private static class Keyword {
        String name;
        String imageUrl;

        Keyword(String name, String imageUrl) {
            this.name = name;
            this.imageUrl = imageUrl;
        }
    }

    @FXML
    public void initialize() {
        populateKeywords();
        populateSuggestions();
    }

    //    -----------------keywords------------------------------------------
    private void populateKeywords() {
        List<Keyword> keywords = List.of(
                new Keyword("ایرانی", "/images/kw_irani.jpg"),
                new Keyword("فست فود", "/images/kw_fastfood.jpg"),
                new Keyword("کباب", "/images/kw_kebab.jpg"),
                new Keyword("پیتزا", "/images/kw_pizza.jpg"),
                new Keyword("برگر", "/images/kw_burger_1.jpg"),
                new Keyword("ساندویچ", "/images/kw_sandwich_1.jpg"),
                new Keyword("پاستا", "/images/kw_italy_1.jpg"),
                new Keyword("سوخاری", "/images/kw_sokhari_1.jpg"),
                new Keyword("دریایی", "/images/kw_seafood_1.jpg")
        );

        keywordsHBox.getChildren().clear();
        for (Keyword keyword : keywords) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("keyword_card.fxml"));
                VBox card = loader.load();
                HBox.setMargin(card, new Insets(0, 10, 0, 10));

                KeywordCardController controller = loader.getController();
                controller.setData(keyword.name, keyword.imageUrl);

                keywordsHBox.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //---------------------suggest--------------------------------------------------
    private void populateSuggestions() {

        if (suggestedRestaurantsPane != null) {
            suggestedRestaurantsPane.getChildren().clear();
        }

        BuyerService restaurantService = new BuyerService();

        List<Restaurant> allRestaurants = restaurantService.searchRestaurants("");

        if (allRestaurants != null && !allRestaurants.isEmpty()) {
            Collections.shuffle(allRestaurants);

            int count = Math.min(allRestaurants.size(), 8);
            List<Restaurant> randomRestaurants = allRestaurants.subList(0, count);

            for (Restaurant restaurant : randomRestaurants) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurant_card.fxml"));
                    VBox card = loader.load();

                    RestaurantCardController controller = loader.getController();
                    controller.setData(restaurant);

                    suggestedRestaurantsPane.getChildren().add(card);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // -------------------------restaurantSearch---------------------------------
    @FXML
    void handleSearchRestaurantAction(ActionEvent event) {
        String query = searchTextField.getText();
        if (query == null || query.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "ورودی خالی", "لطفاً عبارت مورد نظر برای جستجو را وارد کنید.");
            return;
        }

        List<Restaurant> restaurantList = buyerService.searchRestaurants(query);

        if (restaurantList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "نتیجه‌ای یافت نشد", "هیچ رستورانی با مشخصات مورد نظر شما یافت نشد.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("search_results.fxml"));
            Parent root = loader.load();

            SearchResultsController resultsController = loader.getController();
            resultsController.populateRestaurantResults(restaurantList);

            Stage stage = new Stage();
            stage.setTitle("نتایج جستجو برای: " + query);
            stage.setScene(new Scene(root));
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            stage.setX(screenBounds.getMinX());
            stage.setY(screenBounds.getMinY());
            stage.setWidth(screenBounds.getWidth());
            stage.setHeight(screenBounds.getHeight());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "خطای برنامه", "خطایی در بارگذاری صفحه نتایج رخ داد.");
        }
    }

    //--------------------------cart-------------------------------------------
    @FXML
    void handleShowCartClicked(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("shopping-cart-page.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("سبد خرید شما");
            stage.setScene(new Scene(root));


            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }


    //----------------------------profile edit page------------------------------------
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
        }
    }

    //    --------------favorite restaurant page--------------------------
    @FXML
    void handleShowFavoriteslicked(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("favorites_page.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("موردعلاقه ها");
            stage.setScene(new Scene(root));

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    //---------------
    @FXML
    void handleShowWalletClicked(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("wallet_page.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("کیف پول");
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //-----------------foodSearch-------------------------------------------------------------
    @FXML
    void handleSearchItemAction(ActionEvent event) {
        String query = searchTextField.getText();
        if (query == null || query.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "ورودی خالی", "لطفاً عبارت مورد نظر برای جستجو را وارد کنید.");
            return;
        }

        List<FoodItem> foodList = buyerService.searchFoodItems(query);

        if (foodList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "نتیجه‌ای یافت نشد", "هیچ رستورانی با مشخصات مورد نظر شما یافت نشد.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("search_results.fxml"));
            Parent root = loader.load();

            SearchResultsController resultsController = loader.getController();
            resultsController.populateItemResults(foodList);

            Stage stage = new Stage();
            stage.setTitle("نتایج جستجو برای: " + query);
            stage.setScene(new Scene(root));
            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
            stage.setX(screenBounds.getMinX());
            stage.setY(screenBounds.getMinY());
            stage.setWidth(screenBounds.getWidth());
            stage.setHeight(screenBounds.getHeight());
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "خطای برنامه", "خطایی در بارگذاری صفحه نتایج رخ داد.");
        }
    }
}