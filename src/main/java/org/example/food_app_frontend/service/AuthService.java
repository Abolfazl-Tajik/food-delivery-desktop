package org.example.food_app_frontend.service;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.food_app_frontend.request.RegisterRequest;
import org.example.food_app_frontend.response.LoginResponse;
import org.example.food_app_frontend.util.AuthManager;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthService {
    public static final String REGISTERED = "ثبت نام موفقیت آمیز بود. وارد شوید.";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080") + "/";

    private static HttpResponse<String> sendRequest(String endpoint, String method, String jsonBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // تبدیل پاسخ به رشته
    private static String handleResponse(HttpResponse<String> response) {
        int statusCode = response.statusCode();
        String body = response.body();

        if (statusCode >= 200 && statusCode < 300) {

            return REGISTERED;
        } else {
            return "خطا: " + statusCode + " - " + body;
        }
    }

    private static String escapeJson(String value) {
        if (value == null) return "";
        return new String(com.fasterxml.jackson.core.io.JsonStringEncoder.getInstance().quoteAsString(value));
    }

    public static String registerUser(RegisterRequest registerRequest) {
        String RoleEnum = "";
        if (registerRequest.getRole().equals("پیک")) {
            RoleEnum = "COURIER";
        } else if (registerRequest.getRole().equals("خریدار")) {
            RoleEnum = "BUYER";
        } else if (registerRequest.getRole().equals("فروشنده")) {
            RoleEnum = "SELLER";
        }
        try {
            String jsonBody = String.format(
                    "{\"full_name\":\"%s\",\"phone\":\"%s\",\"email\":\"%s\"," +
                            "\"password\":\"%s\",\"role\":\"%s\",\"address\":\"%s\"}",
                    escapeJson(registerRequest.getFull_name()),
                    escapeJson(registerRequest.getPhone()),
                    escapeJson(registerRequest.getEmail()),
                    escapeJson(registerRequest.getPassword()),
                    escapeJson(RoleEnum),
                    escapeJson(registerRequest.getAddress())
            );

            HttpResponse<String> response = sendRequest("auth/register", "POST", jsonBody);
            return handleResponse(response);
        } catch (Exception e) {
            return "خطا: " + e.getMessage();
        }
    }





    public static LoginResponse parseLoginResponse(String json) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);

        return mapper.readValue(json, LoginResponse.class);
    }


    public static LoginResponse loginUser(String phone, String password) {
        try {
            String jsonBody = String.format(
                    "{\"phone\":\"%s\",\"password\":\"%s\"}",
                    escapeJson(phone),
                    escapeJson(password)
            );

            HttpResponse<String> response = sendRequest("auth/login", "POST", jsonBody);

            if (response.statusCode() == 200) {
                LoginResponse loginResponse = parseLoginResponse(response.body());
                AuthManager.login(
                        loginResponse.getToken(),
                        loginResponse.getUser().getFull_name()
                );
                return loginResponse;
            } else {
                System.err.println("Login failed: " + response.statusCode() + " - " + response.body());
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}