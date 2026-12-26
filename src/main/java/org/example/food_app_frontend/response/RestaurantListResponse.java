package org.example.food_app_frontend.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestaurantListResponse {

    @JsonProperty("restaurants")
    private List<RestaurantResponse> restaurants;

    public RestaurantListResponse() {}

}