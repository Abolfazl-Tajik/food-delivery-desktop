package org.example.food_app_frontend;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.food_app_frontend.model.BankInfo;
import org.example.food_app_frontend.service.ProfileService;
import org.example.food_app_frontend.model.UserProfile;
import org.example.food_app_frontend.util.AuthManager;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

public class ProfilePageController {

    @FXML
    private ImageView profileImageView;
    @FXML
    private TextField fullNameField, phoneField, emailField, addressField, bankNameField, accountNumberField;
    @FXML
    private Button saveButton, logoutButton;
    @FXML
    private Label statusLabel;

    private final ProfileService profileService = new ProfileService();
    private UserProfile currentUserProfile;

    @FXML
    public void initialize() {
        loadUserProfile();
    }

    private void loadUserProfile() {
        Task<UserProfile> loadTask = new Task<>() {
            @Override
            protected UserProfile call() throws Exception {
                return profileService.getUserProfile();
            }
        };

        loadTask.setOnSucceeded(event -> {
            this.currentUserProfile = loadTask.getValue();
            if (currentUserProfile != null) {
                populateFields(currentUserProfile);
            } else {
                statusLabel.setText("خطا در دریافت اطلاعات پروفایل.");
                statusLabel.setTextFill(Color.RED);
            }
        });

        loadTask.setOnFailed(event -> {
            statusLabel.setText("خطای شبکه.");
            statusLabel.setTextFill(Color.RED);
        });

        new Thread(loadTask).start();
    }

    private void populateFields(UserProfile profile) {
        fullNameField.setText(profile.getFull_name());
        phoneField.setText(profile.getPhone());
        emailField.setText(profile.getEmail());
        addressField.setText(profile.getAddress());
        if (profile.getBankInfo() != null) {
            bankNameField.setText(profile.getBankInfo().getBankName());
            accountNumberField.setText(profile.getBankInfo().getAccountNumber());
        }
        displayProfileImage(profile.getProfileImageBase64());

    }


    private void displayProfileImage(String base64Image) {
        if (base64Image != null && !base64Image.isEmpty()) {
            try {
                byte[] decodedBytes = Base64.getDecoder().decode(base64Image);
                Image image = new Image(new ByteArrayInputStream(decodedBytes));
                profileImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error decoding profile image, loading default.");
                loadDefaultProfileImage();
            }
        } else {
            loadDefaultProfileImage();
        }
    }

    private void loadDefaultProfileImage() {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/images/default-prof.png"));
            profileImageView.setImage(defaultImage);
        } catch (Exception e) {
            System.err.println("Could not load the default profile image!");
        }
    }


    @FXML
    void handleImageUpload(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("انتخاب عکس پروفایل");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) profileImageView.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
                String base64String = Base64.getEncoder().encodeToString(fileContent);

                if (currentUserProfile != null) {
                    currentUserProfile.setProfileImageBase64(base64String);
                }

                Image newImage = new Image(new ByteArrayInputStream(fileContent));
                profileImageView.setImage(newImage);

                statusLabel.setText("عکس جدید انتخاب شد. برای ذخیره کلیک کنید.");
                statusLabel.setTextFill(Color.BLUE);

            } catch (IOException e) {
                e.printStackTrace();
                statusLabel.setText("خطا در خواندن فایل عکس.");
                statusLabel.setTextFill(Color.RED);
            }
        }
    }

    @FXML
    void handleSave(ActionEvent event) {
        if (currentUserProfile == null) {
            statusLabel.setText("اطلاعات پروفایل هنوز بارگذاری نشده است.");
            statusLabel.setTextFill(Color.ORANGE);
            return;
        }

        currentUserProfile.setFull_name(fullNameField.getText());
        currentUserProfile.setPhone(phoneField.getText());
        currentUserProfile.setEmail(emailField.getText());
        currentUserProfile.setAddress(addressField.getText());

        BankInfo bankInfo = currentUserProfile.getBankInfo();
        if (bankInfo == null) {
            bankInfo = new BankInfo();
        }
        bankInfo.setBankName(bankNameField.getText());
        bankInfo.setAccountNumber(accountNumberField.getText());
        currentUserProfile.setBankInfo(bankInfo);

        boolean success = profileService.updateUserProfile(currentUserProfile);

        if (success) {
            statusLabel.setText("تغییرات با موفقیت ذخیره شد.");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            statusLabel.setText("خطا در ذخیره تغییرات.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        AuthManager.logout();
        try {
            List<Window> openStages = new ArrayList<>(Stage.getWindows());
            for (Window window : openStages) {
                window.hide();
            }
            String fxmlPath = "login.fxml";
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlPath)));
            Stage stage = new Stage();
            stage.setTitle("ورود به سیستم");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
        profileService.logoutUser();

    }
}
