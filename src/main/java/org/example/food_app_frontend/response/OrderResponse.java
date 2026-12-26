package org.example.food_app_frontend.response; // Or your equivalent model package

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.OrderStatus;

import java.util.List;


@Getter
@Setter
// This annotation prevents the app from crashing if the JSON has extra fields
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderResponse {

    private int id;

    @JsonProperty("delivery_address")
    private String deliveryAddress;

    @JsonProperty("customer_id")
    private int customerId;

    @JsonProperty("vendor_id")
    private int vendorId;

    @JsonProperty("coupon_id")
    private Long couponId;

    @JsonProperty("item_ids")
    private List<Long> itemIds;

    @JsonProperty("raw_price")
    private Long rawPrice;

    @JsonProperty("tax_fee")
    private int taxFee;

    @JsonProperty("additional_fee")
    private int additionalFee;

    @JsonProperty("courier_fee")
    private int courierFee;

    @JsonProperty("pay_price")
    private double payPrice;

    @JsonProperty("courier_id")
    private int courierId;

    private OrderStatus status;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;
}