package org.example.food_app_frontend;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.service.BuyerService;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class KeywordCardController {
    @FXML
    private ImageView keywordImageView;
    @FXML
    private Label keywordLabel;
    private final BuyerService buyerService = new BuyerService();

    public void setData(String name, String imageUrl) {
        keywordLabel.setText(name);
        try {
            keywordImageView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(imageUrl))));
        } catch (Exception e) {
            System.err.println("Could not load image: " + imageUrl);
        }
    }

    @FXML
    void handleCardClick(MouseEvent event) {
        String query = this.keywordLabel.getText();
        List<FoodItem> foodList = buyerService.searchFoodItems(query);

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
        }
    }
}