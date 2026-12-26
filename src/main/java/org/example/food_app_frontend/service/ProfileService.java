package org.example.food_app_frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.food_app_frontend.model.UserProfile;

import java.net.http.HttpClient;

import org.example.food_app_frontend.util.AuthManager;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ProfileService {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";

    public UserProfile getUserProfile() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "auth/profile"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("content-type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), UserProfile.class);
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public boolean updateUserProfile(UserProfile profile) {
        try {
            String jsonBody = objectMapper.writeValueAsString(profile);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "auth/profile"))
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

    public boolean logoutUser() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "auth/logout"))
                    .header("Authorization", "Bearer " + AuthManager.getToken())
                    .header("content-type", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

