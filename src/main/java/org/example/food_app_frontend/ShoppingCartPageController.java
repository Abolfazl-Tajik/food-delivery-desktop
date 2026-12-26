package org.example.food_app_frontend;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.CartItem;
import org.example.food_app_frontend.model.ShoppingCart;

import java.io.IOException;

public class ShoppingCartPageController {

    @FXML
    private TableView<CartItem> cartTableView;
    @FXML
    private TableColumn<CartItem, String> nameColumn;
    @FXML
    private TableColumn<CartItem, Integer> priceColumn;
    @FXML
    private TableColumn<CartItem, Integer> totalColumn;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private TableColumn<CartItem, String> vendorColumn;
    @FXML
    private TableColumn<CartItem, Void> actionColumn;

    @FXML
    public void initialize() {
        nameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFoodItem().getName()));

        priceColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getFoodItem().getPrice()));

        totalColumn.setCellValueFactory(cellData -> {
            CartItem item = cellData.getValue();
            int total = item.getFoodItem().getPrice() * item.getQuantity();
            return new SimpleObjectProperty<>(total);
        });

        String initialVendorName = ShoppingCart.getInstance().getCurrentVendorName();
        final String displayVendorName = (initialVendorName == null) ? "نامشخص" : initialVendorName;

        vendorColumn.setCellValueFactory(cellData -> new SimpleStringProperty(displayVendorName));
        setupActionColumn();

        loadCartData();
    }

    private void loadCartData() {
        ShoppingCart cart = ShoppingCart.getInstance();
        ObservableList<CartItem> cartItems = FXCollections.observableArrayList(cart.getItems());
        cartTableView.setItems(cartItems);

        // 3. محاسبه و نمایش جمع کل
        int grandTotal = cartItems.stream()
                .mapToInt(item -> item.getFoodItem().getPrice() * item.getQuantity())
                .sum();
        grandTotalLabel.setText("جمع کل: " + grandTotal + " تومان");
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btnPlus = new Button("+");
            private final Button btnMinus = new Button("-");
            private final Label lblQuantity = new Label();
            private final HBox pane = new HBox(10, btnMinus, lblQuantity, btnPlus);

            {
                btnPlus.getStyleClass().add("quantity-plus-button");
                btnMinus.getStyleClass().add("quantity-mines-button");
                btnMinus.setScaleX(0.7);
                btnMinus.setScaleY(0.7);
                btnPlus.setScaleX(0.7);
                btnPlus.setScaleY(0.7);
                btnPlus.setCursor(Cursor.HAND);
                btnMinus.setCursor(Cursor.HAND);
                pane.setAlignment(Pos.CENTER);
                btnPlus.setOnAction(event -> {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    cartItem.incrementQuantity();
                    refreshCartView();
                });

                btnMinus.setOnAction(event -> {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    if (cartItem.getQuantity() > 1) {
                        cartItem.decrementQuantity();
                    } else {
                        ShoppingCart.getInstance().removeItem(cartItem.getFoodItem().getId());
                    }
                    refreshCartView();
                });
            }

            private void refreshCartView() {
                ObservableList<CartItem> currentItems = FXCollections.observableArrayList(ShoppingCart.getInstance().getItems());
                cartTableView.setItems(currentItems);
                cartTableView.refresh();

                int grandTotal = currentItems.stream()
                        .mapToInt(item -> item.getFoodItem().getPrice() * item.getQuantity())
                        .sum();
                grandTotalLabel.setText("جمع کل: " + grandTotal + " تومان");
            }

            private void loadCartData() {
                refreshCartView();
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    CartItem cartItem = getTableView().getItems().get(getIndex());
                    lblQuantity.setText(String.valueOf(cartItem.getQuantity()));
                    setGraphic(pane);
                }
            }
        });
    }

    @FXML
    void handleContinueToCheckout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("checkout_page.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("تکمیل سفارش");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}