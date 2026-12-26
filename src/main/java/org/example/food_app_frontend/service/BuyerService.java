package org.example.food_app_frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.request.ItemFilterRequest;
import org.example.food_app_frontend.request.SearchRequest;
import org.example.food_app_frontend.util.AuthManager; // فرض می‌کنیم توکن از اینجا گرفته می‌شود

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BuyerService {
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public List<Restaurant> searchRestaurants(String query) {
        try {
            List<String> keywordsList = Arrays.asList(query.trim().split("\\s+"));
            SearchRequest searchRequest = new SearchRequest(query, keywordsList);

            String jsonBody = objectMapper.writeValueAsString(searchRequest);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "vendors"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<List<Restaurant>>() {
                });
            } else if (response.statusCode() == 401) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText("لطفا لاگ ابن کنید");
                alert.showAndWait();                return Collections.emptyList();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText(response.body());
                alert.showAndWait();

                System.err.println("Error from API: " + response.statusCode() + " - " + response.body());
                return Collections.emptyList();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
    public List<FoodItem> searchFoodItems(String query) {
        try {
            List<String> keywordsList = Arrays.asList(query.trim().split("\\s+"));
            ItemFilterRequest searchRequest = new ItemFilterRequest(query,null ,keywordsList);
            Integer price=null;
            String jsonBody = objectMapper.writeValueAsString(searchRequest);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "items"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<List<FoodItem>>() {});
            } else if (response.statusCode() == 401) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText("لطفا لاگ ابن کنید");
                alert.showAndWait();
                return Collections.emptyList();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Something went wrong");
                alert.setContentText(response.body());
                alert.showAndWait();

                System.err.println("ارور: " + response.statusCode() + " - " + response.body());
                return Collections.emptyList();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}