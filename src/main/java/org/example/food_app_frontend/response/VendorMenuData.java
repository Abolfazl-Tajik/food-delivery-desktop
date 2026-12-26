package org.example.food_app_frontend.response;

import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;

import java.util.List;
import java.util.Map;
@Getter
@Setter
public class VendorMenuData {
    private Restaurant vendor;
    private List<String> menuTitles;
    private Map<String, List<FoodItem>> foodsByMenu;

    public VendorMenuData(Restaurant vendor, List<String> menuTitles, Map<String, List<FoodItem>> foodsByMenu) {
        this.vendor = vendor;
        this.menuTitles = menuTitles;
        this.foodsByMenu = foodsByMenu;
    }

}