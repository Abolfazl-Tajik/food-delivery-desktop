package org.example.food_app_frontend.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ItemFilterRequest {
    private String search;
    private Integer price;
    private List<String> keywords;
    public ItemFilterRequest(String search, Integer price, List<String> keywords) {
        this.search = search;
        this.price = price;
        this.keywords = keywords;
    }
}