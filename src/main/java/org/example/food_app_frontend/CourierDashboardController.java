package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.food_app_frontend.service.CourierService;
import org.example.food_app_frontend.model.OrderStatus;
import org.example.food_app_frontend.response.OrderResponse;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class CourierDashboardController {
    //    ------available tab--------------------------------------
    @FXML
    private TableView<OrderResponse> availableTable;
    @FXML
    private TableColumn<OrderResponse, Long> availableOrderIdColumn;
    @FXML
    private TableColumn<OrderResponse, String> availableAddressColumn;
    @FXML
    private TableColumn<OrderResponse, Double> availableFeeColumn;
    @FXML
    private TableColumn<OrderResponse, Void> availableActionColumn;
    //-------------my deliveries-------------------------------
    @FXML
    private TableView<OrderResponse> myDeliveriesTable;
    @FXML
    private TableColumn<OrderResponse, Long> myOrderIdColumn;
    @FXML
    private TableColumn<OrderResponse, String> myAddressColumn;
    @FXML
    private TableColumn<OrderResponse, String> myStatusColumn;
    @FXML
    private TableColumn<OrderResponse, Void> myActionColumn;

    private final CourierService courierService = new CourierService();

    @FXML
    public void initialize() {
        setupTables();
        refreshAll(null);
    }

    @FXML
    void refreshAll(ActionEvent event) {
        loadAvailableDeliveries();
        loadMyDeliveries();
    }
    @FXML
    void goProfile(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("profile.fxml")));
            Stage stage = new Stage();
            stage.setTitle("پروفایل کاربری");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupTables() {
        availableOrderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        availableAddressColumn.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        availableFeeColumn.setCellValueFactory(new PropertyValueFactory<>("courierFee"));

        availableActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("قبول");

            {
                btn.getStyleClass().add("main-btn");
                btn.setCursor(Cursor.HAND);
                btn.setOnAction(event -> {
                    OrderResponse order = getTableView().getItems().get(getIndex());
                    if (courierService.updateDeliveryStatus(order.getId(), "ON_THE_WAY")) {
                        refreshAll(null);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        myOrderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        myAddressColumn.setCellValueFactory(new PropertyValueFactory<>("deliveryAddress"));
        myStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        myActionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button();

            {
                btn.getStyleClass().add("main-btn");
                btn.setCursor(Cursor.HAND);
                btn.setOnAction(event -> {
                    OrderResponse order = getTableView().getItems().get(getIndex());
                    if (courierService.updateDeliveryStatus(order.getId(), "COMPLETED")) {
                        refreshAll(null);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    OrderResponse order = getTableView().getItems().get(getIndex());
                    if (order.getStatus() == OrderStatus.ON_THE_WAY) {
                        btn.setText("Delivered");
                        btn.setCursor(Cursor.HAND);
                        btn.getStyleClass().add("main-btn");
                        setGraphic(btn);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });
    }

    private void loadAvailableDeliveries() {
        Task<List<OrderResponse>> task = new Task<>() {
            @Override
            protected List<OrderResponse> call() throws Exception {
                return courierService.getAvailableDeliveries();
            }
        };

        task.setOnSucceeded(event -> {
            availableTable.setItems(FXCollections.observableArrayList(task.getValue()));
        });

        task.setOnFailed(event -> task.getException().printStackTrace());

        new Thread(task).start();
    }

    private void loadMyDeliveries() {
        Task<List<OrderResponse>> task = new Task<>() {
            @Override
            protected List<OrderResponse> call() throws Exception {
                return courierService.getMyDeliveries();
            }
        };

        task.setOnSucceeded(event -> {
            myDeliveriesTable.setItems(FXCollections.observableArrayList(task.getValue()));
        });

        task.setOnFailed(event -> task.getException().printStackTrace());

        new Thread(task).start();
    }
}