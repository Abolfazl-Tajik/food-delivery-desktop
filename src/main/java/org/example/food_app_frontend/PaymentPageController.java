package org.example.food_app_frontend;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.paint.Color;
import org.example.food_app_frontend.model.PaymentMethod;
import org.example.food_app_frontend.request.PaymentRequest;
import org.example.food_app_frontend.service.PaymentService;

public class PaymentPageController {
    @FXML
    private ToggleGroup paymentToggleGroup;
    @FXML
    private RadioButton walletRadio;
    @FXML
    private RadioButton onlineRadio;
    @FXML
    private Label statusLabel;

    private long orderId;
    private PaymentService paymentService = new PaymentService();

    public void initData(long orderId) {
        this.orderId = orderId;
    }

    @FXML
    void handlePay(ActionEvent event) {
        RadioButton selectedRadio = (RadioButton) paymentToggleGroup.getSelectedToggle();
        if (selectedRadio == null) {
            statusLabel.setText("لطفا یک روش پرداخت انتخاب کنید.");
            statusLabel.setTextFill(Color.RED);
            return;
        }

        PaymentMethod method = selectedRadio == walletRadio ? PaymentMethod.WALLET : PaymentMethod.ONLINE;

        PaymentRequest request = new PaymentRequest(this.orderId, method);
        boolean success = paymentService.processPayment(request);

        if (success) {
            statusLabel.setText("پرداخت با موفقیت انجام شد!");
            statusLabel.setTextFill(Color.GREEN);
        } else {
            statusLabel.setText("خطا در فرآیند پرداخت.");
            statusLabel.setTextFill(Color.RED);
        }
    }
}
