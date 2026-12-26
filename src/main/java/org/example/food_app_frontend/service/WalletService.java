package org.example.food_app_frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.food_app_frontend.model.Transaction;
import org.example.food_app_frontend.response.OrderResponse;
import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class WalletService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";

    public boolean topUpWallet(int amount) {
        try {
            String jsonBody = "{\"amount\":" + amount + "}";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "wallet/top-up"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<Transaction> getTransactionHistory() {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "transactions"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .GET().build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


            if (response.statusCode() == 200) {
                List<Transaction> transactions = objectMapper.readValue(response.body(), new TypeReference<>() {
                });
                return transactions;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    public List<OrderResponse> getOrderHistory() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "orders/history"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("Content-Type", "application/json")
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), new TypeReference<List<OrderResponse>>() {
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
}
