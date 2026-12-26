package org.example.food_app_frontend;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.Comment;
import org.example.food_app_frontend.model.OrderStatus;
import org.example.food_app_frontend.model.Transaction;
import org.example.food_app_frontend.response.OrderResponse;
import org.example.food_app_frontend.service.RatingService;
import org.example.food_app_frontend.service.WalletService;

import java.io.IOException;
import java.util.List;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;


public class WalletPageController {


    @FXML
    private TableView<Comment> myReviewsTable;
    @FXML
    private TableColumn<Comment, String> reviewCommentColumn;
    @FXML
    private TableColumn<Comment, Integer> reviewRatingColumn;
    @FXML
    private TableColumn<Comment, Void> reviewActionsColumn;
    private final RatingService ratingService = new RatingService();


    // ---------------------- شارژ کیف پول---------------
    @FXML
    private TextField amountField;
    @FXML
    private Label topUpStatusLabel;

    // ------------------ تاریخچه تراکنش‌ها------------------
    @FXML
    private TableView<Transaction> transactionsTable;
    @FXML
    private TableColumn<Transaction, Integer> transIdColumn;
    @FXML
    private TableColumn<Transaction, Integer> transOrderIdColumn;
    @FXML
    private TableColumn<Transaction, String> transMethodColumn;
    @FXML
    private TableColumn<Transaction, String> transStatusColumn;

    // ---------------- تاریخچه سفارشات-----------------------
    @FXML
    private TableView<OrderResponse> ordersTable;
    @FXML
    private TableColumn<OrderResponse, Integer> orderIdColumn;
    @FXML
    private TableColumn<OrderResponse, Double> orderPriceColumn;
    @FXML
    private TableColumn<OrderResponse, OrderStatus> orderStatusColumn;
    @FXML
    private TableColumn<OrderResponse, String> orderDateColumn;
    @FXML
    private TableColumn<OrderResponse, Void> orderReviewColumn;

    private final WalletService walletService = new WalletService();

    @FXML
    public void initialize() {
        loadTransactionHistory();
        loadOrderHistory();
        loadMyReviews();

    }

    private void loadMyReviews() {
        reviewCommentColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getComment()));
        reviewRatingColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getRating()));

        myReviewsTable.setItems(FXCollections.observableArrayList(ratingService.getMyReviews()));
        setupReviewActionsColumn();
    }

    private void setupReviewActionsColumn() {
        reviewActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btnDelete = new Button("حذف");
            private final HBox pane = new HBox(btnDelete);

            {
                btnDelete.getStyleClass().add("main-btn");
                btnDelete.setCursor(Cursor.HAND);
                btnDelete.setOnAction(event -> {
                    Comment comment = getTableView().getItems().get(getIndex());
                    if (ratingService.deleteReview(comment.getId())) {
                        getTableView().getItems().remove(comment);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    @FXML
    void handleTopUp(ActionEvent event) {
        try {
            int amount = Integer.parseInt(amountField.getText());
            if (walletService.topUpWallet(amount)) {
                topUpStatusLabel.setText("کیف پول با موفقیت شارژ شد.");
                topUpStatusLabel.setTextFill(Color.GREEN);
            } else {
                topUpStatusLabel.setText("خطا در فرآیند شارژ.");
                topUpStatusLabel.setTextFill(Color.RED);
            }
        } catch (NumberFormatException e) {
            topUpStatusLabel.setText("لطفا مبلغ را به عدد وارد کنید.");
            topUpStatusLabel.setTextFill(Color.RED);
        }
    }


    private void loadTransactionHistory() {
        transIdColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        transOrderIdColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getOrderId()));
        transMethodColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMethod()));
        transStatusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        List<Transaction> transactions = walletService.getTransactionHistory();
        transactionsTable.setItems(FXCollections.observableArrayList(transactions));
    }

    @FXML
    void handleRefreshOrders(ActionEvent event) {
        loadOrderHistory();
    }

    private void loadOrderHistory() {
        orderIdColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        orderPriceColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getPayPrice()));
        orderStatusColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getStatus()));
        orderDateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCreatedAt()));

        List<OrderResponse> orders = walletService.getOrderHistory();
        ordersTable.setItems(FXCollections.observableArrayList(orders));
        setupReviewButtonColumn();
    }

    private void setupReviewButtonColumn() {
        orderReviewColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("ثبت نظر");

            {
                btn.getStyleClass().add("main-btn");
                btn.setCursor(Cursor.HAND);
                btn.setOnAction(event -> {
                    OrderResponse order = getTableView().getItems().get(getIndex());
                    openReviewForm(order.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void openReviewForm(long orderId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("review-form.fxml"));
            Parent root = loader.load();

            ReviewFormController controller = loader.getController();
            controller.initData(orderId);

            Stage stage = new Stage();
            stage.setTitle("ثبت نظر برای سفارش " + orderId);
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
