package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.food_app_frontend.request.RatingRequest;
import org.example.food_app_frontend.service.RatingService;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ReviewFormController {
    @FXML
    private HBox ratingStars;
    @FXML
    private TextArea commentArea;
    @FXML
    private FlowPane imagePreviewPane;
    @FXML
    private Label statusLabel;

    private final RatingService ratingService = new RatingService();
    private long orderId;
    private int currentRating = 0;
    private final List<String> imageBase64List = new ArrayList<>();

    @FXML
    public void initialize() {
        for (int i = 1; i <= 5; i++) {
            Button star = new Button("☆");
            star.setStyle("-fx-background-color: transparent; -fx-font-size: 24px;");
            final int ratingValue = i;
            star.setOnAction(e -> setRating(ratingValue));
            ratingStars.getChildren().add(star);
        }
    }

    public void initData(long orderId) {
        this.orderId = orderId;
    }

    private void setRating(int rating) {
        this.currentRating = rating;
        for (int i = 0; i < 5; i++) {
            Button star = (Button) ratingStars.getChildren().get(i);
            star.setText(i < rating ? "★" : "☆");
            star.setTextFill(i < rating ? Color.GOLD : Color.BLACK);
        }
    }

    @FXML
    void handleUploadImages(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("انتخاب عکس‌ها");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(getStage());

        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            imageBase64List.clear();
            imagePreviewPane.getChildren().clear();

            for (File file : selectedFiles) {
                try {
                    byte[] fileContent = Files.readAllBytes(file.toPath());
                    imageBase64List.add(Base64.getEncoder().encodeToString(fileContent));

                    ImageView preview = new ImageView(new Image(new ByteArrayInputStream(fileContent)));
                    preview.setFitHeight(100);
                    preview.setFitWidth(100);
                    imagePreviewPane.getChildren().add(preview);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @FXML
    void handleSubmit(ActionEvent event) {
        if (currentRating == 0) {
            statusLabel.setText("لطفا حداقل یک ستاره امتیاز دهید.");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        RatingRequest request = new RatingRequest(orderId, currentRating, commentArea.getText(), imageBase64List);

        if (ratingService.submitReview(request)) {
            statusLabel.setText("نظر شما با موفقیت ثبت شد.");
            statusLabel.setTextFill(Color.GREEN);
            getStage().close();
        } else {
            statusLabel.setText("خطا در ثبت نظر.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    private Stage getStage() {
        return (Stage) statusLabel.getScene().getWindow();
    }
}
