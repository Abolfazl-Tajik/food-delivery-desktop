package org.example.food_app_frontend;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.response.VendorMenuData;
import java.io.IOException;
import java.util.List;

public class RestaurantMenuPageController {
    @FXML private VBox menuVBox;
    @FXML private FlowPane foodFlowPane;
    private VendorMenuData menuData;

    public void initializePage(VendorMenuData data) {
        this.menuData = data;
        menuVBox.getChildren().remove(1, menuVBox.getChildren().size());
        for (String menuTitle : menuData.getMenuTitles()) {
            Button menuButton = new Button(menuTitle);
            menuButton.setMaxWidth(Double.MAX_VALUE);
            menuButton.getStyleClass().add("menu-btn");
            menuButton.setCursor(Cursor.HAND);
            menuButton.setOnAction(event -> handleMenuClick(menuTitle));
            menuVBox.getChildren().add(menuButton);
        }
        if (!menuData.getMenuTitles().isEmpty()) {
            handleMenuClick(menuData.getMenuTitles().get(0));
        }
    }

    private void displayFoodItems(List<FoodItem> items) {
        foodFlowPane.getChildren().clear();
        if (items == null) return;

        Restaurant currentVendor = menuData.getVendor();

        for (FoodItem item : items) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("food_item_card.fxml"));
                VBox card = loader.load();
                FoodItemCardController controller = loader.getController();

                controller.setData(item, currentVendor);

                foodFlowPane.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void handleMenuClick(String selectedMenuTitle) {
        List<FoodItem> itemsToShow = menuData.getFoodsByMenu().get(selectedMenuTitle);
        displayFoodItems(itemsToShow);
    }
}