package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.food_app_frontend.model.Coupon;
import org.example.food_app_frontend.model.OrderItem;
import org.example.food_app_frontend.response.OrderResponse;
import org.example.food_app_frontend.model.ShoppingCart;
import org.example.food_app_frontend.request.OrderRequest;
import org.example.food_app_frontend.service.OrderService;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class CheckoutPageController {
    @FXML
    private TextField addressField, couponField;
    @FXML
    private Label totalPriceLabel, discountLabel, finalPriceLabel, statusLabel;

    private final OrderService orderService = new OrderService();
    private final ShoppingCart cart = ShoppingCart.getInstance();
    private String appliedCouponId = null;
    private int rawPrice = 0;

    @FXML
    public void initialize() {
        rawPrice = cart.getItems().stream()
                .mapToInt(item -> item.getFoodItem().getPrice() * item.getQuantity())
                .sum();
        updatePriceLabels(0);
    }

    @FXML
    void handleApplyCoupon(ActionEvent event) {
        String code = couponField.getText();
        if (code == null || code.isBlank()) return;

        Coupon coupon = orderService.validateCoupon(code);

        if (coupon != null) {
            this.appliedCouponId = String.valueOf(coupon.getCouponCode());
            double discountAmount = 0;


            if ("FIXED".equalsIgnoreCase(coupon.getType())) {
                discountAmount = coupon.getValue();
            } else if ("PERCENT".equalsIgnoreCase(coupon.getType())) {
                discountAmount = (rawPrice * coupon.getValue()) / 100.0;
            }

            updatePriceLabels(discountAmount);
            statusLabel.setText("کد تخفیف با موفقیت اعمال شد.");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            this.appliedCouponId = null;
            updatePriceLabels(0);
            statusLabel.setText("کد تخفیف نامعتبر است.");
            statusLabel.setTextFill(Color.RED);
        }
    }

    private void updatePriceLabels(double discountValue) {
        totalPriceLabel.setText("جمع کل: " + rawPrice + " تومان");
        discountLabel.setText("تخفیف: " + (int) discountValue + " تومان");
        finalPriceLabel.setText("مبلغ نهایی: " + (int) (rawPrice - discountValue) + " تومان");
    }

    @FXML
    void handleFinalizeOrder(ActionEvent event) {
        String address = addressField.getText();
        if (address == null || address.isBlank()) {
            statusLabel.setText("لطفا آدرس را وارد کنید.");
            statusLabel.setTextFill(Color.RED);
            return;
        }


        if (cart.getItems().isEmpty()) {
            statusLabel.setText("سبد خرید شما خالی است!");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        List<OrderItem> orderItems = cart.getItems().stream()
                .map(ci -> new OrderItem(ci.getFoodItem().getId(), ci.getQuantity()))
                .collect(Collectors.toList());

        OrderRequest request = new OrderRequest(address, cart.getCurrentVendorId(), appliedCouponId, orderItems);

        OrderResponse response = orderService.placeOrder(request);
        if (response != null) {
            statusLabel.setText("سفارش شما ثبت شد! در حال انتقال به صفحه پرداخت...");
            statusLabel.setTextFill(Color.GREEN);
            cart.clearCart();
            openPaymentPage(response.getId(), event);
        } else {
            statusLabel.setText("خطا در ثبت سفارش.");
            statusLabel.setTextFill(Color.RED);
        }
    }


    private void openPaymentPage(long orderId, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("payment_page.fxml"));
            Parent root = loader.load();

            PaymentPageController controller = loader.getController();
            controller.initData(orderId);

            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.close();

            Stage paymentStage = new Stage();
            paymentStage.setTitle("پرداخت");
            paymentStage.setScene(new Scene(root));
            paymentStage.initModality(Modality.APPLICATION_MODAL);
            paymentStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}