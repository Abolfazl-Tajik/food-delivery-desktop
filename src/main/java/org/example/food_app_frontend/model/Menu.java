package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
import java.util.HashSet;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Menu {
    private Long id;
    private String title;
    private Restaurant restaurant;
    private Set<FoodItem> items = new HashSet<>();

    public Menu() {}

    public Menu(Long id, String title, Restaurant restaurant, Set<FoodItem> items) {
        this.id = id;
        this.title = title;
        this.restaurant = restaurant;
        this.items = items;
    }
}