package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.PaymentMethod;

@Getter
@Setter
public class PaymentRequest {
    @JsonProperty("order_id")
    private long orderId;
    private PaymentMethod method;

    public PaymentRequest(long orderId, PaymentMethod method) {
        this.orderId = orderId;
        this.method = method;
    }

}