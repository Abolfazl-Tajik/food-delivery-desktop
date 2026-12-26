package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class RatingRequest {
    @JsonProperty("order_id")
    private long orderId;
    private int rating;
    private String comment;
    @JsonProperty("imageBase64")
    private List<String> imagesBase64;
    public RatingRequest(long orderId, int rating, String comment, List<String> imagesBase64) {
        this.orderId = orderId;
        this.rating = rating;
        this.comment = comment;
        this.imagesBase64 = imagesBase64;
    }
}
