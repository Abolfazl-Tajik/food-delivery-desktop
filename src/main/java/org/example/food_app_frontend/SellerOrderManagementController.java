package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.food_app_frontend.model.*;
import org.example.food_app_frontend.service.SellerService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SellerOrderManagementController {

    @FXML private ComboBox<Restaurant> restaurantComboBox;
    @FXML private TableView<SellerOrderData> orderTableView;
    @FXML private TableColumn<SellerOrderData, Long> colOrderId;
    @FXML private TableColumn<SellerOrderData, String> colCustomer;
    @FXML private TableColumn<SellerOrderData, String> colAddress;
    @FXML private TableColumn<SellerOrderData, Double> colPrice;
    @FXML private TableColumn<SellerOrderData, String> colStatus;
    @FXML private TableColumn<SellerOrderData, String> colCreatedAt;
    @FXML private Label lblOrderId;
    @FXML private Label lblCustomerId;
    @FXML private TextArea txtDeliveryAddress;
    @FXML private Label lblCurrentStatus;
    @FXML private Label lblPayPrice;
    @FXML private ListView<String> orderItemsListView;
    @FXML private ChoiceBox<SellerOrderStatus> statusChoiceBox;
    @FXML
    private TableColumn<SellerOrderData, List<SellerOrderItemData>> colItems;
    @FXML private Button btnUpdateStatus;

    private SellerService sellerService;
    private ObservableList<Restaurant> restaurants;
    private ObservableList<SellerOrderData> orders;
    private Restaurant selectedRestaurant;
    private List<FoodItem> allRestaurantFoodItems = List.of();
    @FXML
    private Label lblCreatedAt;
    @FXML
    private Label lblRawPrice;
    @FXML
    private Label lblTaxFee;
    @FXML
    private Label lblAdditionalFee;

    @FXML
    private Label lblCourierFee;

    @FXML
    public void initialize() {
        sellerService = SellerService.getInstance();
        restaurants = FXCollections.observableArrayList();
        orders = FXCollections.observableArrayList();

        restaurantComboBox.setItems(restaurants);
        orderTableView.setItems(orders);

        setupTableColumns();
        setupComboBox();
        setupTableSelectionListener();

        loadRestaurantsIntoComboBox();

        statusChoiceBox.setDisable(true);
        btnUpdateStatus.setDisable(true);
    }

    private void setupComboBox() {
        restaurantComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedRestaurant = newVal;
                loadAllFoodItemsForSelectedRestaurant();
                loadOrdersForSelectedRestaurant();
            }
        });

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
    }


    private void setupTableColumns() {
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("payPrice"));
        colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        colStatus.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getStatus().getDisplayName()));
        colCustomer.setCellValueFactory(cellData -> new SimpleObjectProperty<>(String.valueOf(cellData.getValue().getCustomerId())));
        colItems.setCellValueFactory(new PropertyValueFactory<>("items"));
        colItems.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(List<SellerOrderItemData> items, boolean empty) {
                super.updateItem(items, empty);
                if (empty || items == null || items.isEmpty()) {
                    setText(null);
                } else {
                    String itemsText = items.stream()
                            .map(item -> {
                                String itemName = allRestaurantFoodItems.stream()
                                        .filter(food -> food.getId().equals(item.getItemId()))
                                        .map(FoodItem::getName)
                                        .findFirst()
                                        .orElse("آیتم نامشخص");

                                return String.format("%d عدد %s (ID: %d)",
                                        item.getQuantity(),
                                        itemName,
                                        item.getItemId());
                            })
                            .collect(Collectors.joining("\n"));

                    setText(itemsText);
                    setWrapText(true);
                }
            }
        });
    }

    private void setupTableSelectionListener() {
        orderTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateOrderDetails(newSelection);
            } else {
                clearOrderDetails();
            }
        });
    }

    private void loadRestaurantsIntoComboBox() {
        Task<List<Restaurant>> loadRestaurantsTask = new Task<>() {
            @Override
            protected List<Restaurant> call() {
                return sellerService.getMyRestaurants().orElse(List.of());
            }
        };

        loadRestaurantsTask.setOnSucceeded(event -> {
            List<Restaurant> result = loadRestaurantsTask.getValue();
            restaurants.setAll(result);

            if (!restaurants.isEmpty()) {
                Platform.runLater(() -> {
                    restaurantComboBox.getSelectionModel().selectFirst();
                    Restaurant selected = restaurantComboBox.getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        this.selectedRestaurant = selected;
                        loadOrdersForSelectedRestaurant();
                    }
                });
            }
        });

        loadRestaurantsTask.setOnFailed(event -> loadRestaurantsTask.getException().printStackTrace());
        new Thread(loadRestaurantsTask).start();
    }

    private void loadOrdersForSelectedRestaurant() {
        if (selectedRestaurant == null) {
            orders.clear();
            return;
        }

        Task<List<SellerOrderData>> loadOrdersTask = new Task<>() {
            @Override
            protected List<SellerOrderData> call() {
                return sellerService.getOrdersForRestaurant(Math.toIntExact(selectedRestaurant.getId())).orElse(List.of());
            }
        };

        loadOrdersTask.setOnSucceeded(event -> {
            orders.setAll(loadOrdersTask.getValue());
        });

        loadOrdersTask.setOnFailed(event -> loadOrdersTask.getException().printStackTrace());
        new Thread(loadOrdersTask).start();
    }

    private void populateOrderDetails(SellerOrderData order) {
        lblOrderId.setText(String.valueOf(order.getId()));
        lblCustomerId.setText(String.valueOf(order.getCustomerId()));
        txtDeliveryAddress.setText(order.getDeliveryAddress());
        lblCurrentStatus.setText(order.getStatus().getDisplayName());
        lblPayPrice.setText(String.format("%,.0f تومان", order.getPayPrice()));
        lblCreatedAt.setText(order.getCreatedAt());
        lblAdditionalFee.setText(order.getAdditionalFee().toString());
        lblCourierFee.setText(order.getCourierFee().toString());
        lblTaxFee.setText(order.getTaxFee().toString());
        lblRawPrice.setText(order.getRawPrice().toString());


        if (order.getItems() != null) {
            List<String> itemStrings = order.getItems().stream()
                    .map(item -> "آیتم ID: " + item.getItemId() + " (تعداد: " + item.getQuantity() + ")")
                    .collect(Collectors.toList());
            orderItemsListView.setItems(FXCollections.observableArrayList(itemStrings));
        }
        ObservableList<SellerOrderStatus> availableStatuses = FXCollections.observableArrayList();
        for (SellerOrderStatus nextStatus : SellerOrderStatus.values()) {
            if (isValidStatusTransition(order.getStatus(), nextStatus)) {
                availableStatuses.add(nextStatus);
            }
        }
        statusChoiceBox.setItems(availableStatuses);

        if (availableStatuses.isEmpty()) {
            statusChoiceBox.setDisable(true);
            btnUpdateStatus.setDisable(true);
            statusChoiceBox.getSelectionModel().clearSelection();
        } else {
            statusChoiceBox.setDisable(false);
            btnUpdateStatus.setDisable(false);
            statusChoiceBox.getSelectionModel().selectFirst();
        }

    }

    private void clearOrderDetails() {
        lblOrderId.setText("-");
        lblCustomerId.setText("-");
        txtDeliveryAddress.clear();
        lblCurrentStatus.setText("-");
        lblPayPrice.setText("-");
        orderItemsListView.setItems(FXCollections.emptyObservableList());
        statusChoiceBox.setDisable(true);
        btnUpdateStatus.setDisable(true);
    }

    @FXML
    private void handleUpdateOrderStatus() {
        if (orderTableView.getSelectionModel().getSelectedItem() == null) {
            showAlert(Alert.AlertType.WARNING, "خطا", "لطفاً ابتدا یک سفارش را انتخاب کنید.");
            return;
        }

        SellerOrderStatus newStatus = statusChoiceBox.getValue();
        if (newStatus == null) {
            showAlert(Alert.AlertType.WARNING, "خطا", "لطفاً یک وضعیت جدید انتخاب کنید.");
            return;
        }

        long orderId = orderTableView.getSelectionModel().getSelectedItem().getId();

        Task<Boolean> updateTask = new Task<>() {
            @Override
            protected Boolean call() {
                return sellerService.updateOrderStatus(orderId, newStatus.name());
            }
        };

        updateTask.setOnSucceeded(event -> {
            if (updateTask.getValue()) {
                showAlert(Alert.AlertType.INFORMATION, "موفق", "وضعیت سفارش با موفقیت به‌روز شد.");
                loadOrdersForSelectedRestaurant();
            } else {
                showAlert(Alert.AlertType.ERROR, "خطا", "به‌روزرسانی وضعیت سفارش با شکست مواجه شد.");
            }
        });

        updateTask.setOnFailed(event -> updateTask.getException().printStackTrace());
        new Thread(updateTask).start();
    }
    @FXML
    private void handleRefreshOrders(ActionEvent event) {
        loadOrdersForSelectedRestaurant();
    }
    private void showAlert(Alert.AlertType type, String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    private void loadAllFoodItemsForSelectedRestaurant() {
        if (selectedRestaurant == null) {
            allRestaurantFoodItems = List.of();
            return;
        }
        Optional<List<FoodItem>> optionalFoodItems = sellerService.getFoodItemsForRestaurant(Math.toIntExact(selectedRestaurant.getId()));

        allRestaurantFoodItems = optionalFoodItems.orElse(List.of());

    }


    private boolean isValidStatusTransition(SellerOrderStatus current, SellerOrderStatus next) {
        if (current == null || next == null) return false;

        switch (current) {
            case WAITING_VENDOR:
                return next == SellerOrderStatus.FINDING_COURIER || next == SellerOrderStatus.CANCELLED;
            case SUBMITTED:
                return next == SellerOrderStatus.WAITING_VENDOR || next == SellerOrderStatus.UNPAID_AND_CANCELLED;
            default:
                return false;
        }
    }
}
