package org.example.food_app_frontend.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.Comment;

import java.util.List;

@Getter
@Setter
public class ItemReviewsResponse {
    @JsonProperty("avg_rating")
    private double avgRating;
    private List<Comment> comments;
}
