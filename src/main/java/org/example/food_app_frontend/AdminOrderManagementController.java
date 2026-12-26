package org.example.food_app_frontend;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.food_app_frontend.model.AdminOrder;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.OrderItem;
import org.example.food_app_frontend.model.OrderStatus;
import org.example.food_app_frontend.service.AdminService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class AdminOrderManagementController {

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private TextField txtVendorId;
    @FXML private TextField txtCustomerId;
    @FXML private TextField txtCourierId;
    @FXML private TableView<AdminOrder> orderTable;
    @FXML private TableColumn<AdminOrder, Integer> colId;
    @FXML private TableColumn<AdminOrder, String> colDeliveryAddress;
    @FXML private TableColumn<AdminOrder, Integer> colCustomerId;
    @FXML private TableColumn<AdminOrder, Integer> colVendorId;
    @FXML private TableColumn<AdminOrder, List<OrderItem>> colItems;
    @FXML private TableColumn<AdminOrder, Double> colPayPrice;
    @FXML private TableColumn<AdminOrder, OrderStatus> colStatus;
    @FXML private TableColumn<AdminOrder, String> colCreatedAt;
    @FXML private TableColumn<AdminOrder, Long> colRawPrice;
    @FXML private TableColumn<AdminOrder, Integer> colTaxFee;
    @FXML private TableColumn<AdminOrder, Integer> colAdditionalFee;
    @FXML private TableColumn<AdminOrder, Integer> colCourierId;
    @FXML private TableColumn<AdminOrder, Integer> colCourierFee;


    private AdminService adminService;
    private ObservableList<AdminOrder> masterOrderList;
    private Map<Long, String> foodItemNamesCache = new ConcurrentHashMap<>();

    @FXML
    public void initialize() {
        adminService = AdminService.getInstance();
        masterOrderList = FXCollections.observableArrayList();

        setupTableColumns();
        setupFilters();

        orderTable.setItems(masterOrderList);
        loadInitialData();
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDeliveryAddress.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        colCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colVendorId.setCellValueFactory(new PropertyValueFactory<>("vendorId"));
        colPayPrice.setCellValueFactory(new PropertyValueFactory<>("payPrice"));
        colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colRawPrice.setCellValueFactory(new PropertyValueFactory<>("rawPrice"));
        colTaxFee.setCellValueFactory(new PropertyValueFactory<>("taxFee"));
        colAdditionalFee.setCellValueFactory(new PropertyValueFactory<>("additionalFee"));
        colCourierId.setCellValueFactory(new PropertyValueFactory<>("courierId"));
        colCourierFee.setCellValueFactory(new PropertyValueFactory<>("courierFee"));
        colItems.setCellValueFactory(new PropertyValueFactory<>("items"));
        colItems.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(List<OrderItem> items, boolean empty) {
                super.updateItem(items, empty);
                if (empty || items == null || items.isEmpty()) {
                    setText(null);
                } else {
                    String itemsText = items.stream()
                            .map(item -> {
                                String itemName = foodItemNamesCache.getOrDefault(item.getItem_id(), "ID: " + item.getItem_id());
                                return String.format("%s (%d عدد)", itemName, item.getQuantity());
                            })
                            .collect(Collectors.joining("\n"));
                    setText(itemsText);
                    setWrapText(true);
                }
            }
        });
    }

    private void setupFilters() {
        cmbStatusFilter.getItems().add("همه");
        for (OrderStatus status : OrderStatus.values()) {
            cmbStatusFilter.getItems().add(status.name());
        }
        cmbStatusFilter.getSelectionModel().selectFirst();
        txtSearch.textProperty().addListener((obs, old, aNew) -> loadOrders());
        cmbStatusFilter.valueProperty().addListener((obs, old, aNew) -> loadOrders());
        txtVendorId.textProperty().addListener((obs, old, aNew) -> loadOrders());
        txtCustomerId.textProperty().addListener((obs, old, aNew) -> loadOrders());
        txtCourierId.textProperty().addListener((obs, old, aNew) -> loadOrders());
    }


    private void loadInitialData() {
        Task<Void> startupTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                adminService.getFoodItems().ifPresent(foodItems -> {
                    foodItemNamesCache.clear();
                    foodItems.forEach(item -> foodItemNamesCache.put(item.getId(), item.getName()));
                });
                return null;
            }
        };

        startupTask.setOnSucceeded(event -> {

            loadOrders();
        });

        startupTask.setOnFailed(event -> startupTask.getException().printStackTrace());
        new Thread(startupTask).start();
    }

    private void loadOrders() {
        Map<String, String> filters = new HashMap<>();
        String searchTerm = txtSearch.getText();
        if (searchTerm != null && !searchTerm.isEmpty()) {
            filters.put("search", searchTerm);
        }
        String vendorId = txtVendorId.getText();
        if (vendorId != null && !vendorId.isEmpty()) {
            filters.put("vendor", vendorId);
        }
        String customerId = txtCustomerId.getText();
        if (customerId != null && !customerId.isEmpty()) {
            filters.put("customer", customerId);
        }
        String courierId = txtCourierId.getText();
        if (courierId != null && !courierId.isEmpty()) {
            filters.put("courier", courierId);
        }
        String selectedStatus = cmbStatusFilter.getSelectionModel().getSelectedItem();
        if (selectedStatus != null && !selectedStatus.equals("همه")) {
            filters.put("status", selectedStatus);
        }

        Task<List<AdminOrder>> loadOrdersTask = new Task<>() {
            @Override
            protected List<AdminOrder> call() throws Exception {
                return adminService.getOrders(filters).orElse(List.of());
            }
        };

        loadOrdersTask.setOnSucceeded(event -> {
            masterOrderList.setAll(loadOrdersTask.getValue());
        });

        loadOrdersTask.setOnFailed(event -> {
            loadOrdersTask.getException().printStackTrace();
        });

        new Thread(loadOrdersTask).start();
    }

    @FXML
    private void handleClearFilters() {
        txtSearch.clear();
        cmbStatusFilter.getSelectionModel().selectFirst();
        txtVendorId.clear();
        txtCustomerId.clear();
        txtCourierId.clear();
    }

}