package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {
    private long id;
    private int rating;
    private String comment;
    @JsonProperty("item_id")
    private long itemId;
    @JsonProperty("imageBase64")
    private List<String> imagesBase64;
}
