package org.example.food_app_frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.food_app_frontend.model.Coupon;
import org.example.food_app_frontend.request.OrderRequest;
import org.example.food_app_frontend.response.OrderResponse;
import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class OrderService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";


    public Coupon validateCoupon(String couponCode) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "coupons?coupon_code="+couponCode))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Coupon.class);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }


    public OrderResponse placeOrder(OrderRequest orderRequest) {
        try {
            String jsonBody = objectMapper.writeValueAsString(orderRequest);

//            System.out.println("-----------------------------------------");
//            System.out.println(jsonBody);
//            System.out.println("-----------------------------------------");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "orders"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), OrderResponse.class); // OrderResponse کلاسی برای پاسخ دریافتی است
            } else {


                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}