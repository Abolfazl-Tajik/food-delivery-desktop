package org.example.food_app_frontend.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItem {
    private FoodItem foodItem;
    private Restaurant restaurant; // <-- این فیلد اضافه شد
    private int quantity;

    public CartItem(FoodItem foodItem, Restaurant restaurant) { // <-- سازنده تغییر کرد
        this.foodItem = foodItem;
        this.restaurant = restaurant; // <-- مقداردهی شد
        this.quantity = 1;
    }
    public void incrementQuantity() {
        this.quantity++;
    }
    public void decrementQuantity() {
        if (this.quantity > 0) {
            this.quantity--;
        }
    }
}