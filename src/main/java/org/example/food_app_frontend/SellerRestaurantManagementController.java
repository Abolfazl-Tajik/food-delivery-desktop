package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.service.SellerService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

public class SellerRestaurantManagementController {

    @FXML
    private ListView<Restaurant> restaurantListView;
    @FXML
    private Label formTitleLabel;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtAddress;
    @FXML
    private TextField txtPhone;
    @FXML
    private TextField txtLogoBase64;
    @FXML
    private Button btnChooseLogo;
    @FXML
    private TextField txtTaxFee;
    @FXML
    private TextField txtAdditionalFee;
    @FXML
    private Label lblMessage;

    private SellerService sellerService;
    private ObservableList<Restaurant> restaurants;
    private Restaurant selectedRestaurant;

    @FXML
    public void initialize() {
        sellerService = SellerService.getInstance();
        restaurants = FXCollections.observableArrayList();
        restaurantListView.setItems(restaurants);

        restaurantListView.setCellFactory(lv -> new javafx.scene.control.ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant restaurant, boolean empty) {
                super.updateItem(restaurant, empty);
                if (empty || restaurant == null) {
                    setText(null);
                } else {
                    setText(restaurant.getName() + " (" + restaurant.getAddress() + ")");
                }
            }
        });

        restaurantListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedRestaurant = newSelection;
                populateForm(selectedRestaurant);
                formTitleLabel.setText("ویرایش رستوران: " + selectedRestaurant.getName());
            }
        });

        loadRestaurants();
    }

    @FXML
    private void loadRestaurants() {
        lblMessage.setText("");
        Optional<List<Restaurant>> optionalRestaurants = sellerService.getMyRestaurants();
        Platform.runLater(() -> {
            if (optionalRestaurants.isPresent()) {
                restaurants.clear();
                restaurants.addAll(optionalRestaurants.get());
                lblMessage.setText("رستوران‌ها با موفقیت بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری رستوران‌ها.");
            }
            clearForm();
            formTitleLabel.setText("افزودن رستوران جدید");
            selectedRestaurant = null;
        });
    }

    @FXML
    private void handleAddRestaurant() {
        clearForm();
        formTitleLabel.setText("افزودن رستوران جدید");
        selectedRestaurant = null;
    }

    @FXML
    private void handleChooseLogo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("انتخاب عکس لوگو");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(new Stage());

        if (selectedFile != null) {
            try {
                byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
                String base64String = Base64.getEncoder().encodeToString(fileContent);
                txtLogoBase64.setText(base64String);
                lblMessage.setText("عکس با موفقیت انتخاب و به Base64 تبدیل شد.");
            } catch (IOException e) {
                e.printStackTrace();
                lblMessage.setText("خطا در خواندن فایل عکس: " + e.getMessage());
            }
        }
    }


    @FXML
    private void handleSaveRestaurant() {
        lblMessage.setText("");
        String name = txtName.getText();
        String address = txtAddress.getText();
        String phone = txtPhone.getText();
        String logoBase64 = txtLogoBase64.getText();
        String taxFeeText = txtTaxFee.getText();
        String additionalFeeText = txtAdditionalFee.getText();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty() || taxFeeText.isEmpty() || additionalFeeText.isEmpty()) {
            lblMessage.setText("لطفاً تمام فیلدهای اجباری را پر کنید.");
            return;
        }

        Integer taxFee;
        Integer additionalFee;
        try {
            taxFee = Integer.parseInt(taxFeeText);
            additionalFee = Integer.parseInt(additionalFeeText);
            if (taxFee < 0 || additionalFee < 0) {
                lblMessage.setText("مالیات و هزینه اضافی نمی‌توانند منفی باشند.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("مالیات و هزینه اضافی باید عدد باشند.");
            return;
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);
        if (!logoBase64.isEmpty()) {
            restaurant.setLogoBase64(logoBase64);
        } else {
            restaurant.setLogoBase64(null);
        }

        restaurant.setTax_fee(taxFee);
        restaurant.setAdditional_fee(additionalFee);

        if (selectedRestaurant == null) {
            Optional<Restaurant> createdRestaurant = sellerService.createRestaurant(restaurant);
            Platform.runLater(() -> {
                if (createdRestaurant.isPresent()) {
                    lblMessage.setText("رستوران با موفقیت ایجاد شد.");
                    loadRestaurants();
                } else {
                    lblMessage.setText("خطا در ایجاد رستوران.");
                }
            });
        } else {
            restaurant.setId(selectedRestaurant.getId());
            Optional<Restaurant> updatedRestaurant = sellerService.updateRestaurant(Math.toIntExact(selectedRestaurant.getId()), restaurant);
            Platform.runLater(() -> {
                if (updatedRestaurant.isPresent()) {
                    lblMessage.setText("رستوران با موفقیت به‌روزرسانی شد.");
                    loadRestaurants();
                } else {
                    System.err.println("Error updating restaurant: " + updatedRestaurant.empty());
                    lblMessage.setText("خطا در به‌روزرسانی رستوران.");
                }
            });
        }
    }

    @FXML
    private void handleCancelEdit() {
        clearForm();
        formTitleLabel.setText("افزودن رستوران جدید");
        selectedRestaurant = null;
        restaurantListView.getSelectionModel().clearSelection();
        lblMessage.setText("");
    }

    private void populateForm(Restaurant restaurant) {
        txtName.setText(restaurant.getName());
        txtAddress.setText(restaurant.getAddress());
        txtPhone.setText(restaurant.getPhone());
        txtLogoBase64.setText(restaurant.getLogoBase64() != null ? restaurant.getLogoBase64() : "");
        txtTaxFee.setText(String.valueOf(restaurant.getTax_fee()));
        txtAdditionalFee.setText(String.valueOf(restaurant.getAdditional_fee()));
    }

    private void clearForm() {
        txtName.clear();
        txtAddress.clear();
        txtPhone.clear();
        txtLogoBase64.clear();
        txtTaxFee.clear();
        txtAdditionalFee.clear();
    }
}