package org.example.food_app_frontend.model;

import org.example.food_app_frontend.exception.DifferentVendorException;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ShoppingCart {
    private static final ShoppingCart INSTANCE = new ShoppingCart();

    private final Map<Long, CartItem> items;
    private Long currentVendorId = null;
    private String currentVendorName = null;

    private ShoppingCart() {
        items = new ConcurrentHashMap<>();
    }

    public static ShoppingCart getInstance() {
        return INSTANCE;
    }

    public void addItem(FoodItem foodItem, Restaurant restaurant) throws DifferentVendorException {
        if (foodItem == null || restaurant == null) {
            return;
        }

        long itemVendorId = restaurant.getId();

        if (items.isEmpty()) {
            currentVendorId = itemVendorId;
            currentVendorName = restaurant.getName();
        }

        if (itemVendorId != currentVendorId) {
            throw new DifferentVendorException("شما فقط می‌توانید از یک رستوران در هر سفارش خرید کنید.");
        }

        CartItem existingItem = items.get(foodItem.getId());
        if (existingItem != null) {
            existingItem.incrementQuantity();
        } else {
            // در اینجا هم باید رستوران را به CartItem پاس بدهیم
            items.put(foodItem.getId(), new CartItem(foodItem, restaurant));
        }
    }
    public void removeItem(long foodItemId) {
        items.remove(foodItemId);
        // اگر سبد خرید خالی شد، اطلاعات رستوران را هم ریست می‌کنیم
        if (items.isEmpty()) {
            currentVendorId = null;
            currentVendorName = null;
        }
    }

    public void clearCart() {
        items.clear();
        currentVendorId = null;
        currentVendorName = null;
    }
    // Add this method to your ShoppingCart.java class

    public Long getCurrentVendorId() {
        return currentVendorId;
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public String getCurrentVendorName() {
        return currentVendorName;
    }
}