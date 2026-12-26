package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.OrderItem;

import java.util.List;
@Getter
@Setter
public class OrderRequest {
    @JsonProperty("delivery_address")
    private String deliveryAddress;
    @JsonProperty("vendor_id")
    private long vendorId;
    @JsonProperty("coupon_id")
    private String couponId;
    private List<OrderItem> items;

    public OrderRequest(String deliveryAddress, long vendorId, String couponId, List<OrderItem> items) {
        this.deliveryAddress = deliveryAddress;
        this.vendorId = vendorId;
        this.couponId = couponId;
        this.items = items;
    }
}
