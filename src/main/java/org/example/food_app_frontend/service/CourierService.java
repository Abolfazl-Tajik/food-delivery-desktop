package org.example.food_app_frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.control.Alert;
import org.example.food_app_frontend.response.OrderResponse;
import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class CourierService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";

    // دریافت لیست سفارش‌های موجود برای پذیرش
    public List<OrderResponse> getAvailableDeliveries() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "deliveries/available"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("content-type", "application/json")
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<>() {});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new ArrayList<>();
    }

    // دریافت لیست سفارش‌های پذیرفته شده توسط پیک فعلی
    public List<OrderResponse> getMyDeliveries() {
        try {
            // فرض می‌کنیم این اندپوینت برای گرفتن سفارش‌های پذیرفته شده وجود دارد
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "deliveries/my"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("content-type", "application/json")
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<>() {});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new ArrayList<>();
    }

    // متد کلیدی برای آپدیت کردن وضعیت یک سفارش
    public boolean updateDeliveryStatus(long orderId, String newStatus) {
        try {
            String jsonBody = "{\"status\":\"" + newStatus + "\"}";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "deliveries/" + orderId))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText(response.body());
            return response.statusCode() == 200;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}