package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class FoodItem {
    private Long id;
    private String name;
    private String imageBase64;
    private String description;
    private int price;
    private Integer supply;
    private List<String> keywords;
    private boolean active;
    private Restaurant restaurant;

    public FoodItem() {}

    public FoodItem(Long id, String name, String imageBase64, String description, Integer price, Integer supply, List<String> keywords) {
        this.id = id;
        this.name = name;
        this.imageBase64 = imageBase64;
        this.description = description;
        this.price = price;
        this.supply = supply;
        this.keywords = keywords;
    }
    private long vendorId;
    private String vendorName;
}