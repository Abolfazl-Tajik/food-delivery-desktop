package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Menu;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.service.SellerService;
import java.util.List;
import java.util.Optional;

public class SellerMenuManagementController {

    @FXML
    private ComboBox<Restaurant> restaurantComboBox;
    @FXML
    private ListView<Menu> menuListView;
    @FXML
    private TextField txtNewMenuTitle;
    @FXML
    private Button btnCreateMenu;
    @FXML
    private Button btnDeleteMenu;
    @FXML
    private Label currentMenuLabel;
    @FXML
    private ListView<FoodItem> restaurantFoodItemsListView;
    @FXML
    private ListView<FoodItem> menuFoodItemsListView;
    @FXML
    private Button btnAddItemToMenu;
    @FXML
    private Button btnRemoveItemFromMenu;
    @FXML
    private Label lblMessage;

    private SellerService sellerService;
    private ObservableList<Restaurant> restaurants;
    private ObservableList<Menu> menus;
    private ObservableList<FoodItem> restaurantFoodItems;
    private ObservableList<FoodItem> menuFoodItems;

    private Restaurant selectedRestaurant;
    private Menu selectedMenu;

    @FXML
    public void initialize() {
        sellerService = SellerService.getInstance();
        restaurants = FXCollections.observableArrayList();
        menus = FXCollections.observableArrayList();
        restaurantFoodItems = FXCollections.observableArrayList();
        menuFoodItems = FXCollections.observableArrayList();

        restaurantComboBox.setItems(restaurants);
        menuListView.setItems(menus);
        restaurantFoodItemsListView.setItems(restaurantFoodItems);
        menuFoodItemsListView.setItems(menuFoodItems);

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

        menuListView.setCellFactory(lv -> new ListCell<Menu>() {
            @Override
            protected void updateItem(Menu item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getTitle());
            }
        });

        restaurantFoodItemsListView.setCellFactory(lv -> new ListCell<FoodItem>() {
            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        menuFoodItemsListView.setCellFactory(lv -> new ListCell<FoodItem>() {
            @Override
            protected void updateItem(FoodItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        restaurantComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedRestaurant = newVal;
                loadMenusForSelectedRestaurant();
                loadRestaurantFoodItems();
            } else {
                menus.clear();
                restaurantFoodItems.clear();
                menuFoodItems.clear();
                currentMenuLabel.setText("آیتم‌های غذایی منوی: [منو را انتخاب کنید]");
                btnDeleteMenu.setVisible(false);
            }
        });

        menuListView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedMenu = newSelection;
                currentMenuLabel.setText("آیتم‌های غذایی منوی: " + selectedMenu.getTitle());
                loadFoodItemsForSelectedMenu();
                btnDeleteMenu.setVisible(true);
            } else {
                selectedMenu = null;
                menuFoodItems.clear();
                currentMenuLabel.setText("آیتم‌های غذایی منوی: [منو را انتخاب کنید]");
                btnDeleteMenu.setVisible(false);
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

    private void loadMenusForSelectedRestaurant() {
        if (selectedRestaurant == null) {
            menus.clear();
            return;
        }
        lblMessage.setText("در حال بارگذاری منوها برای " + selectedRestaurant.getName() + "...");
        Optional<List<Menu>> optionalMenus = sellerService.getMenusByRestaurantId(Math.toIntExact(selectedRestaurant.getId()));
        Platform.runLater(() -> {
            if (optionalMenus.isPresent()) {
                menus.clear();
                menus.addAll(optionalMenus.get());
                lblMessage.setText("منوها با موفقیت بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری منوها.");
            }
            menuListView.getSelectionModel().clearSelection();
            selectedMenu = null;
            menuFoodItems.clear();
            currentMenuLabel.setText("آیتم‌های غذایی منوی: [منو را انتخاب کنید]");
            btnDeleteMenu.setVisible(false);
        });
    }

    private void loadRestaurantFoodItems() {
        if (selectedRestaurant == null) {
            restaurantFoodItems.clear();
            return;
        }
        lblMessage.setText("در حال بارگذاری غذاهای رستوران...");
        Optional<List<FoodItem>> optionalFoodItems = sellerService.getFoodItemsForRestaurant(Math.toIntExact(selectedRestaurant.getId()));
        Platform.runLater(() -> {
            if (optionalFoodItems.isPresent()) {
                restaurantFoodItems.clear();
                restaurantFoodItems.addAll(optionalFoodItems.get());
                lblMessage.setText("غذاهای رستوران بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری غذاهای رستوران.");
            }
        });
    }

    private void loadFoodItemsForSelectedMenu() {
        if (selectedRestaurant == null || selectedMenu == null) {
            menuFoodItems.clear();
            return;
        }
        lblMessage.setText("در حال بارگذاری غذاهای منو...");
        Optional<List<FoodItem>> optionalFoodItems = sellerService.getFoodsByMenuTitleAndRestaurantId(Math.toIntExact(selectedRestaurant.getId()), selectedMenu.getTitle());
        Platform.runLater(() -> {
            if (optionalFoodItems.isPresent()) {
                menuFoodItems.clear();
                menuFoodItems.addAll(optionalFoodItems.get());
                lblMessage.setText("غذاهای منو با موفقیت بارگذاری شدند.");
            } else {
                lblMessage.setText("خطا در بارگذاری غذاهای منو.");
            }
        });
    }

    @FXML
    private void handleRefreshMenus() {
        loadMenusForSelectedRestaurant();
        loadRestaurantFoodItems();
    }

    @FXML
    private void handleCreateMenu() {
        lblMessage.setText("");
        if (selectedRestaurant == null) {
            lblMessage.setText("لطفاً ابتدا یک رستوران را انتخاب کنید.");
            return;
        }
        String menuTitle = txtNewMenuTitle.getText();
        if (menuTitle.isEmpty()) {
            lblMessage.setText("لطفاً عنوان منو را وارد کنید.");
            return;
        }

        boolean success = sellerService.createMenu(Math.toIntExact(selectedRestaurant.getId()), menuTitle);
        Platform.runLater(() -> {
            if (success) {
                lblMessage.setText("منو با موفقیت ایجاد شد.");
                txtNewMenuTitle.clear();
                loadMenusForSelectedRestaurant();
            } else {
                lblMessage.setText("خطا در ایجاد منو. ممکن است منویی با این نام از قبل وجود داشته باشد یا خطای دیگری رخ داده باشد.");
            }
        });
    }

    @FXML
    private void handleDeleteMenu() {
        lblMessage.setText("");
        if (selectedRestaurant == null || selectedMenu == null) {
            lblMessage.setText("لطفاً یک منو را برای حذف انتخاب کنید و از انتخاب رستوران مطمئن شوید.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "آیا مطمئن هستید که می‌خواهید منوی '" + selectedMenu.getTitle() + "' را حذف کنید؟", ButtonType.YES, ButtonType.NO);
        alert.setTitle("تایید حذف منو");
        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            boolean success = sellerService.deleteMenu(Math.toIntExact(selectedRestaurant.getId()), selectedMenu.getTitle());
            Platform.runLater(() -> {
                if (success) {
                    lblMessage.setText("منو با موفقیت حذف شد.");
                    loadMenusForSelectedRestaurant();
                } else {
                    lblMessage.setText("خطا در حذف منو.");
                }
            });
        }
    }

    @FXML
    private void handleAddItemToMenu() {
        lblMessage.setText("");
        if (selectedRestaurant == null || selectedMenu == null) {
            lblMessage.setText("لطفاً یک رستوران و یک منو را انتخاب کنید.");
            return;
        }
        FoodItem foodItemToAdd = restaurantFoodItemsListView.getSelectionModel().getSelectedItem();
        if (foodItemToAdd == null) {
            lblMessage.setText("لطفاً یک غذا از لیست 'غذاهای موجود در رستوران' انتخاب کنید.");
            return;
        }

        boolean success = sellerService.addItemToMenu(Math.toIntExact(selectedRestaurant.getId()), selectedMenu.getTitle(), foodItemToAdd.getId());
        Platform.runLater(() -> {
            if (success) {
                lblMessage.setText("غذا با موفقیت به منو اضافه شد.");
                loadFoodItemsForSelectedMenu();
            } else {
                lblMessage.setText("خطا در اضافه کردن غذا به منو. ممکن است غذا از قبل در منو باشد یا خطای دیگری رخ داده باشد.");
            }
        });
    }

    @FXML
    private void handleRemoveItemFromMenu() {
        lblMessage.setText("");
        if (selectedRestaurant == null || selectedMenu == null) {
            lblMessage.setText("لطفاً یک رستوران و یک منو را انتخاب کنید.");
            return;
        }
        FoodItem foodItemToRemove = menuFoodItemsListView.getSelectionModel().getSelectedItem();
        if (foodItemToRemove == null) {
            lblMessage.setText("لطفاً یک غذا از لیست 'غذاهای موجود در این منو' انتخاب کنید.");
            return;
        }

        boolean success = sellerService.deleteItemFromMenu(Math.toIntExact(selectedRestaurant.getId()), selectedMenu.getTitle(), foodItemToRemove.getId());
        Platform.runLater(() -> {
            if (success) {
                lblMessage.setText("غذا با موفقیت از منو حذف شد.");
                loadFoodItemsForSelectedMenu();
            } else {
                lblMessage.setText("خطا در حذف غذا از منو.");
            }
        });
    }
}