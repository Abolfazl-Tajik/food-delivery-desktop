package org.example.food_app_frontend.model; 

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SellerOrderItemData { // نام جدید برای مدل آیتم‌های سفارش در بخش فروشنده
//    @JsonProperty("item_id")
    private Long itemId;
    private Integer quantity;

    public SellerOrderItemData() {}

    public SellerOrderItemData(Long itemId, Integer quantity) {
        this.itemId = itemId;
        this.quantity = quantity;
    }
}