package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {
    @JsonProperty("item_id")
    private long itemId;
    private int quantity;
}
