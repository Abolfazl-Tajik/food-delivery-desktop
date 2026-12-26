package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty; // Added for itemId mapping
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItem {

    @JsonProperty("item_id") // Name asli ke entezar darid
    @JsonAlias("itemId")
    private long item_id;
    private int quantity;

    public OrderItem() {}

    public OrderItem(Long itemId, int quantity) {
        this.item_id = itemId;
        this.quantity = quantity;
    }
}
