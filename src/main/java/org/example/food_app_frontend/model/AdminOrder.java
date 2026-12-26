package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminOrder {
    private int id;
    @JsonProperty("delivery_address")
    private String deliveryAddress;
    @JsonProperty("customer_id")
    private int customerId;
    @JsonProperty("vendor_id")
    private int vendorId;
    private List<OrderItem> items; // Changed from OrderItem to FrontendOrderItem
    @JsonProperty("raw_price")
    private Long rawPrice;
    @JsonProperty("tax_fee")
    private int taxFee;
    @JsonProperty("additional_fee")
    private int additionalFee;
    @JsonProperty("courier_fee")
    private int courierFee;
    @JsonProperty("pay_price")
    private Double payPrice;
    @JsonProperty("courier_id")
    private int courierId;
    private OrderStatus status;
    @JsonProperty("created_at")
    private String createdAt;
    @JsonProperty("updated_at")
    private String updatedAt;

    // Constructors
    public AdminOrder() {}

    public AdminOrder(int id, String deliveryAddress, int customerId, int vendorId, List<OrderItem> items, Long rawPrice, int taxFee, int additionalFee, int courierFee, Double payPrice, int courierId, OrderStatus status, String createdAt, String updatedAt) {
        this.id = id;
        this.deliveryAddress = deliveryAddress;
        this.customerId = customerId;
        this.vendorId = vendorId;
        this.items = items;
        this.rawPrice = rawPrice;
        this.taxFee = taxFee;
        this.additionalFee = additionalFee;
        this.courierFee = courierFee;
        this.payPrice = payPrice;
        this.courierId = courierId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

}
