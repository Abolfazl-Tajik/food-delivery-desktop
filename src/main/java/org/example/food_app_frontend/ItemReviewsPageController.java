package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.food_app_frontend.model.Comment;
import org.example.food_app_frontend.response.ItemReviewsResponse;
import org.example.food_app_frontend.service.RatingService;

import java.io.ByteArrayInputStream;
import java.util.Base64;

public class ItemReviewsPageController {
    @FXML private Label avgRatingLabel;
    @FXML private ListView<Comment> reviewsListView;

    private final RatingService ratingService = new RatingService();

    public void initData(long itemId) {
        Task<ItemReviewsResponse> loadTask = new Task<>() {
            @Override
            protected ItemReviewsResponse call() {
                return ratingService.getReviewsForItem(itemId);
            }
        };

        loadTask.setOnSucceeded(e -> {
            ItemReviewsResponse response = loadTask.getValue();
            if (response != null) {
                avgRatingLabel.setText(String.format("میانگین امتیاز: %.1f", response.getAvgRating()));
                reviewsListView.setItems(FXCollections.observableArrayList(response.getComments()));
            }
        });

        loadTask.setOnFailed(e -> loadTask.getException().printStackTrace());

        reviewsListView.setCellFactory(param -> new ListCell<>() {
            private final VBox container = new VBox(10);
            private final Label starsLabel = new Label();
            private final Label commentLabel = new Label();
            private final FlowPane imagesPane = new FlowPane(10, 10);

            {
                commentLabel.setWrapText(true);
                container.setPadding(new Insets(15));

                container.getStyleClass().add("review-container");
                starsLabel.getStyleClass().add("review-stars");
                commentLabel.getStyleClass().add("review-comment");

                container.getChildren().addAll(starsLabel, commentLabel, imagesPane);
            }

            @Override
            protected void updateItem(Comment item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    starsLabel.setText("★".repeat(item.getRating()) + "☆".repeat(5 - item.getRating()));

                    commentLabel.setText(item.getComment());

                    imagesPane.getChildren().clear();
                    if (item.getImagesBase64() != null && !item.getImagesBase64().isEmpty()) {
                        for (String base64Image : item.getImagesBase64()) {
                            try {
                                byte[] decodedBytes = Base64.getDecoder().decode(base64Image);
                                ImageView imageView = new ImageView(new Image(new ByteArrayInputStream(decodedBytes)));
                                imageView.setFitHeight(100);
                                imageView.setFitWidth(100);
                                imageView.setPreserveRatio(true);
                                imagesPane.getChildren().add(imageView);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    setGraphic(container);
                }
            }
        });

        new Thread(loadTask).start();
    }
}