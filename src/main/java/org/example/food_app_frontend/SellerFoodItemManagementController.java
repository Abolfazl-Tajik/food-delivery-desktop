package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.service.SellerService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SellerFoodItemManagementController {

    @FXML
    private ComboBox<Restaurant> restaurantComboBox;
    @FXML
    private ListView<FoodItem> foodItemListView;
    @FXML
    private Label formTitleLabel;
    @FXML
    private Button btnChooseImage;
    @FXML
    private Label lblImageFileName;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtImageBase64;
    @FXML
    private TextArea txtDescription;
    @FXML
    private TextField txtPrice;
    @FXML
    private TextField txtSupply;
    @FXML
    private TextField txtKeywords;
    @FXML
    private Label lblMessage;
    @FXML
    private Button btnDeleteFoodItem;

    private SellerService sellerService;
    private ObservableList<Restaurant> restaurants;
    private ObservableList<FoodItem> foodItems;
    private Restaurant selectedRestaurant;
    private FoodItem selectedFoodItem;

    @FXML
    public void initialize() {
        sellerService = SellerService.getInstance();
        restaurants = FXCollections.observableArrayList();
        foodItems = FXCollections.observableArrayList();
        restaurantComboBox.setItems(restaurants);
        foodItemListView.setItems(foodItems);

        restaurantComboBox.setCellFactory(lv -> new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        restaurantComboBox.setButtonCell(new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        foodItemListView.setCellFactory(lv -> new ListCell<FoodItem>() {
            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (قیمت: " + item.getPrice() + ", موجودی: " + item.getSupply() + ")");
                }
            }
        });

        restaurantComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedRestaurant = newVal;
                loadFoodItemsForSelectedRestaurant();
            } else {
                foodItems.clear();
            }
        });

        foodItemListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedFoodItem = newSelection;
                populateForm(selectedFoodItem);
                formTitleLabel.setText("ویرایش غذا: " + selectedFoodItem.getName());
                btnDeleteFoodItem.setVisible(true);
            } else {
                btnDeleteFoodItem.setVisible(false);
            }
        });

        loadRestaurantsIntoComboBox();
    }

    private void loadRestaurantsIntoComboBox() {
        lblMessage.setText("در حال بارگذاری رستوران‌ها...");
        Optional<List<Restaurant>> optionalRestaurants = sellerService.getMyRestaurants();
        Platform.runLater(() -> {
            if (optionalRestaurants.isPresent()) {
                restaurants.clear();
                restaurants.addAll(optionalRestaurants.get());
                if (!restaurants.isEmpty()) {
                    restaurantComboBox.getSelectionModel().selectFirst();
                }
                lblMessage.setText("رستوران‌ها بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری رستوران‌ها.");
            }
        });
    }

    private void loadFoodItemsForSelectedRestaurant() {
        if (selectedRestaurant == null) {
            foodItems.clear();
            return;
        }
        lblMessage.setText("در حال بارگذاری غذاها برای " + selectedRestaurant.getName() + "...");
        Optional<List<FoodItem>> optionalFoodItems = sellerService.getFoodItemsForRestaurant(Math.toIntExact(selectedRestaurant.getId()));
        Platform.runLater(() -> {
            if (optionalFoodItems.isPresent()) {
                foodItems.clear();
                foodItems.addAll(optionalFoodItems.get());
                lblMessage.setText("غذاها با موفقیت بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری غذاها.");
            }
            clearForm();
            formTitleLabel.setText("افزودن غذای جدید");
            selectedFoodItem = null;
        });
    }

    @FXML
    private void handleRefreshFoodItems() {
        loadFoodItemsForSelectedRestaurant();
    }

    @FXML
    private void handleAddFoodItem() {
        if (selectedRestaurant == null) {
            lblMessage.setText("لطفاً ابتدا یک رستوران را انتخاب کنید.");
            return;
        }
        clearForm();
        formTitleLabel.setText("افزودن غذای جدید به " + selectedRestaurant.getName());
        selectedFoodItem = null;
        foodItemListView.getSelectionModel().clearSelection();
        btnDeleteFoodItem.setVisible(false);
    }

    @FXML
    private void handleSaveFoodItem() {
        lblMessage.setText("");
        if (selectedRestaurant == null) {
            lblMessage.setText("لطفاً ابتدا یک رستوران را انتخاب کنید.");
            return;
        }

        String name = txtName.getText();
        String imageBase64 = txtImageBase64.getText();
        String description = txtDescription.getText();
        String priceText = txtPrice.getText();
        String supplyText = txtSupply.getText();
        String keywordsText = txtKeywords.getText();

        if (name.isEmpty() || description.isEmpty() || priceText.isEmpty() || supplyText.isEmpty() || keywordsText.isEmpty()) {
            lblMessage.setText("لطفاً تمام فیلدهای اجباری را پر کنید.");
            return;
        }

        Integer price;
        Integer supply;
        List<String> keywords;
        try {
            price = Integer.parseInt(priceText);
            supply = Integer.parseInt(supplyText);
            if (price < 0 || supply < 0) {
                lblMessage.setText("قیمت و موجودی نمی‌توانند منفی باشند.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("قیمت و موجودی باید عدد باشند.");
            return;
        }

        keywords = Arrays.stream(keywordsText.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        if (keywords.isEmpty()) {
            lblMessage.setText("لطفاً حداقل یک کلمه کلیدی وارد کنید.");
            return;
        }

        FoodItem foodItem = new FoodItem();
        foodItem.setName(name);
        foodItem.setImageBase64(imageBase64.isEmpty() ? null : imageBase64);
        foodItem.setDescription(description);
        foodItem.setPrice(price);
        if (!imageBase64.isEmpty()) {
            foodItem.setImageBase64(imageBase64);
        } else {
            foodItem.setImageBase64(null);
        }
        foodItem.setSupply(supply);
        foodItem.setKeywords(keywords);

        if (selectedFoodItem == null) {
            Optional<FoodItem> createdFoodItem = sellerService.addFoodItem(Math.toIntExact(selectedRestaurant.getId()), foodItem);
            Platform.runLater(() -> {
                if (createdFoodItem.isPresent()) {
                    lblMessage.setText("غذا با موفقیت اضافه شد.");
                    loadFoodItemsForSelectedRestaurant();
                } else {
                    lblMessage.setText("خطا در افزودن غذا.");
                }
            });
        } else {
            foodItem.setId(selectedFoodItem.getId());
            Optional<FoodItem> updatedFoodItem = sellerService.updateFoodItem(Math.toIntExact(selectedRestaurant.getId()), selectedFoodItem.getId(), foodItem);
            Platform.runLater(() -> {
                if (updatedFoodItem.isPresent()) {
                    lblMessage.setText("غذا با موفقیت به‌روزرسانی شد.");
                    loadFoodItemsForSelectedRestaurant();
                } else {
                    lblMessage.setText("خطا در به‌روزرسانی غذا.");
                }
            });
        }
    }

    @FXML
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("انتخاب عکس غذا");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(new Stage());

        if (selectedFile != null) {
            try {
                byte[] fileContent = Files.readAllBytes(selectedFile.toPath());
                String base64String = Base64.getEncoder().encodeToString(fileContent);
                txtImageBase64.setText(base64String);
                lblImageFileName.setText(selectedFile.getName());
                lblMessage.setText("عکس با موفقیت انتخاب و به Base64 تبدیل شد.");
            } catch (IOException e) {
                e.printStackTrace();
                lblMessage.setText("خطا در خواندن فایل عکس: " + e.getMessage());
                lblImageFileName.setText("خطا در انتخاب فایل");
            }
        } else {
            lblImageFileName.setText("فایلی انتخاب نشده");
        }
    }

    @FXML
    private void handleDeleteFoodItem() {
        lblMessage.setText("");
        if (selectedFoodItem == null || selectedRestaurant == null) {
            lblMessage.setText("لطفاً یک آیتم غذایی را برای حذف انتخاب کنید و از انتخاب رستوران مطمئن شوید.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "آیا مطمئن هستید که می‌خواهید " + selectedFoodItem.getName() + " را حذف کنید؟", ButtonType.YES, ButtonType.NO);
        alert.setTitle("تایید حذف");
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            boolean success = sellerService.deleteFoodItem(Math.toIntExact(selectedRestaurant.getId()), selectedFoodItem.getId());
            Platform.runLater(() -> {
                if (success) {
                    lblMessage.setText("غذا با موفقیت حذف شد.");
                    loadFoodItemsForSelectedRestaurant();
                } else {
                    lblMessage.setText("خطا در حذف غذا.");
                }
            });
        }
    }

    @FXML
    private void handleCancelEdit() {
        clearForm();
        formTitleLabel.setText("افزودن غذای جدید");
        selectedFoodItem = null;
        foodItemListView.getSelectionModel().clearSelection();
        btnDeleteFoodItem.setVisible(false);
        lblMessage.setText("");
    }

    private void populateForm(FoodItem foodItem) {
        txtName.setText(foodItem.getName());
        txtImageBase64.setText(foodItem.getImageBase64() != null ? foodItem.getImageBase64() : "");
        lblImageFileName.setText(foodItem.getImageBase64() != null && !foodItem.getImageBase64().isEmpty() ? "عکس غذا بارگذاری شده" : "فایلی انتخاب نشده");
        txtDescription.setText(foodItem.getDescription());
        txtPrice.setText(String.valueOf(foodItem.getPrice()));
        txtSupply.setText(String.valueOf(foodItem.getSupply()));
        txtKeywords.setText(String.join(", ", foodItem.getKeywords() != null ? foodItem.getKeywords() : List.of()));
    }

    private void clearForm() {
        txtName.clear();
        txtImageBase64.clear();
        lblImageFileName.setText("فایلی انتخاب نشده");
        txtDescription.clear();
        txtPrice.clear();
        txtSupply.clear();
        txtKeywords.clear();
    }
}