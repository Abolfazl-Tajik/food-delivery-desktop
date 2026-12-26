package org.example.food_app_frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.response.VendorMenuData;
import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class VendorService {
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public VendorMenuData getVendorDetails(long vendorId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "vendors/" + vendorId))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseVendorResponse(response.body());
            } else if (response.statusCode() == 401) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText("لطفا لاگ ابن کنید");
                alert.showAndWait();
                return null;
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText(response.body());
                alert.showAndWait();
                System.err.println("Error from API: " + response.statusCode() + " - " + response.body());
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    private VendorMenuData parseVendorResponse(String json) throws Exception {
        Map<String, Object> dataMap = objectMapper.readValue(json, new TypeReference<>() {
        });
        Restaurant vendor = objectMapper.convertValue(dataMap.get("vendor"), Restaurant.class);
        List<String> menuTitles = (List<String>) dataMap.get("menu_titles");
        Map<String, List<FoodItem>> foodsByMenu = new HashMap<>();
        for (String menuTitle : menuTitles) {
            List<?> rawFoodItems = (List<?>) dataMap.get(menuTitle);
            List<FoodItem> foodItems = new ArrayList<>();
            if (rawFoodItems != null) {
                for (Object rawFoodItem : rawFoodItems) {
                    foodItems.add(objectMapper.convertValue(rawFoodItem, FoodItem.class));
                }
            }
            foodsByMenu.put(menuTitle, foodItems);
        }
        return new VendorMenuData(vendor, menuTitles, foodsByMenu);
    }
}