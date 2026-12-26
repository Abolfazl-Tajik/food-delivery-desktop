package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.example.food_app_frontend.model.AdminTransaction;
import org.example.food_app_frontend.model.TransactionMethod;
import org.example.food_app_frontend.model.TransactionStatus;
import org.example.food_app_frontend.service.AdminService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AdminTransactionManagementController {

    @FXML
    private TextField txtSearch;
    @FXML
    private TextField txtUserId;
    @FXML
    private ComboBox<String> cmbMethodFilter;
    @FXML
    private ComboBox<String> cmbStatusFilter;
    @FXML
    private TableView<AdminTransaction> transactionTable;
    @FXML
    private TableColumn<AdminTransaction, Long> colId;
    @FXML
    private TableColumn<AdminTransaction, Integer> colOrderId;
    @FXML
    private TableColumn<AdminTransaction, Integer> colUserId;
    @FXML
    private TableColumn<AdminTransaction, TransactionMethod> colMethod;
    @FXML
    private TableColumn<AdminTransaction, Double> colAmount;
    @FXML
    private TableColumn<AdminTransaction, LocalDateTime> colDate;
    @FXML
    private TableColumn<AdminTransaction, TransactionStatus> colStatus;

    private AdminService adminService;
    private ObservableList<AdminTransaction> masterTransactionList;
    private ObservableList<AdminTransaction> filteredTransactionList;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        adminService = AdminService.getInstance();
        masterTransactionList = FXCollections.observableArrayList();
        filteredTransactionList = FXCollections.observableArrayList();

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colOrderId.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        colUserId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        colMethod.setCellValueFactory(new PropertyValueFactory<>("method"));
        colMethod.setCellFactory(column -> new TableCell<AdminTransaction, TransactionMethod>() {
            @Override
            protected void updateItem(TransactionMethod item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    switch (item) {
                        case WALLET:
                            setText("کیف پول");
                            break;
                        case ONLINE:
                            setText("آنلاین");
                            break;
                        default:
                            setText(item.name());
                            break;
                    }
                }
            }
        });

        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setCellFactory(column -> new TableCell<AdminTransaction, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(DATE_TIME_FORMATTER));
                }
            }
        });

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(column -> new TableCell<AdminTransaction, TransactionStatus>() {
            @Override
            protected void updateItem(TransactionStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("نامشخص");
                } else {
                    switch (item) {
                        case SUCCESS:
                            setText("موفق");
                            break;
                        case FAILED:
                            setText("ناموفق");
                            break;
                        default:
                            setText(item.name());
                            break;
                    }
                }
            }
        });

        cmbMethodFilter.getItems().add("همه");
        for (TransactionMethod method : TransactionMethod.values()) {
            cmbMethodFilter.getItems().add(method.name());
        }
        cmbMethodFilter.getSelectionModel().selectFirst();

        cmbStatusFilter.getItems().add("همه");
        for (TransactionStatus status : TransactionStatus.values()) {
            cmbStatusFilter.getItems().add(status.name());
        }
        cmbStatusFilter.getSelectionModel().selectFirst();

        loadTransactions();

        transactionTable.setItems(filteredTransactionList);

        txtSearch.textProperty().addListener((obs, oldText, newText) -> handleFilter());
        txtUserId.textProperty().addListener((obs, oldText, newText) -> handleFilter());
        cmbMethodFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleFilter());
        cmbStatusFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleFilter());
    }

    private void loadTransactions() {
        Map<String, String> filters = new HashMap<>();
        if (!txtSearch.getText().isEmpty()) {
            filters.put("search", txtSearch.getText());
        }
        if (!txtUserId.getText().isEmpty()) {
            filters.put("user", txtUserId.getText());
        }
        String selectedMethod = cmbMethodFilter.getSelectionModel().getSelectedItem();
        if (selectedMethod != null && !selectedMethod.equals("همه")) {
            filters.put("method", selectedMethod);
        }
        String selectedStatus = cmbStatusFilter.getSelectionModel().getSelectedItem();
        if (selectedStatus != null && !selectedStatus.equals("همه")) {
            filters.put("status", selectedStatus);
        }

        Optional<List<AdminTransaction>> transactionsOptional = adminService.getTransactions(filters);
        if (transactionsOptional.isPresent()) {
            masterTransactionList.setAll(transactionsOptional.get());
            filteredTransactionList.setAll(masterTransactionList);
        } else {
            showAlert(Alert.AlertType.ERROR, "خطا", "خطا در بارگذاری تراکنش‌ها", "مشکلی در ارتباط با سرور یا دریافت داده‌ها رخ داد.");
        }
    }

    @FXML
    private void handleFilter() {
        loadTransactions();
    }

    @FXML
    private void handleClearFilters() {
        txtSearch.clear();
        txtUserId.clear();
        cmbMethodFilter.getSelectionModel().selectFirst();
        cmbStatusFilter.getSelectionModel().selectFirst();
        handleFilter();
    }

    private void showAlert(Alert.AlertType alertType, String title, String headerText, String contentText) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(headerText);
        alert.setContentText(contentText);
        alert.showAndWait();
    }
}
