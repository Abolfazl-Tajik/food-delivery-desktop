package org.example.food_app_frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.food_app_frontend.request.PaymentRequest;
import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
// ... سایر import ها

public class PaymentService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";

    public boolean processPayment(PaymentRequest paymentRequest) {
        try {
            String jsonBody = objectMapper.writeValueAsString(paymentRequest);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "payment/online"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();

            return false;
        }
    }
}