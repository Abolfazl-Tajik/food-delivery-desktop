package org.example.food_app_frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.food_app_frontend.model.*; // Import all new models
import org.example.food_app_frontend.request.CouponCreateUpdateRequest;
import org.example.food_app_frontend.request.UserStatusUpdateRequest;
import org.example.food_app_frontend.util.AuthManager;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdminService {
    private static final HttpClient httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).build();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080");
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static AdminService instance;

    private AdminService() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static AdminService getInstance() {
        if (instance == null) {
            instance = new AdminService();
        }
        return instance;
    }

    private HttpRequest.Builder addAuthHeader(HttpRequest.Builder requestBuilder) {
        String token = AuthManager.getToken();
        if (token != null && !token.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + token);
        }
        return requestBuilder;
    }

    private String buildQueryParams(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        return params.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().isEmpty())
                .map(entry -> {
                    try {
                        return URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "=" +
                                URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return "";
                    }
                })
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining("&"));
    }


    public Optional<List<AdminUser>> getUsers() {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/users"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<AdminUser> users = objectMapper.readValue(response.body(), new TypeReference<List<AdminUser>>() {});
                return Optional.of(users);
            } else {
                System.err.println("Error getting users: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting users: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting users: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public boolean updateUserStatus(Long userId, String newStatus) {
        try {
            UserStatusUpdateRequest requestBody = new UserStatusUpdateRequest(newStatus);
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/users/" + userId + "/status"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error updating user status: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error updating user status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public Optional<List<AdminOrder>> getOrders(Map<String, String> filters) {
        try {
            String queryParams = buildQueryParams(filters);
            String uri = BASE_URL + "/admin/orders" + (queryParams.isEmpty() ? "" : "?" + queryParams);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(uri))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<AdminOrder> orders = objectMapper.readValue(response.body(), new TypeReference<List<AdminOrder>>() {});
                return Optional.of(orders);
            } else {
                System.err.println("Error getting orders: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting orders: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting orders: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public Optional<List<AdminTransaction>> getTransactions(Map<String, String> filters) {
        try {
            String queryParams = buildQueryParams(filters);
            String uri = BASE_URL + "/admin/transactions" + (queryParams.isEmpty() ? "" : "?" + queryParams);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(uri))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<AdminTransaction> transactions = objectMapper.readValue(response.body(), new TypeReference<List<AdminTransaction>>() {});
                return Optional.of(transactions);
            } else {
                System.err.println("Error getting transactions: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting transactions: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting transactions: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public Optional<AdminCoupon> createCoupon(CouponCreateUpdateRequest couponRequest) {
        try {
            String jsonBody = objectMapper.writeValueAsString(couponRequest);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/coupons"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                AdminCoupon createdCoupon = objectMapper.readValue(response.body(), AdminCoupon.class);
                return Optional.of(createdCoupon);
            } else {
                System.err.println("Error creating coupon: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error creating coupon: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error creating coupon: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public Optional<List<AdminCoupon>> listCoupons() {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/coupons"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<AdminCoupon> coupons = objectMapper.readValue(response.body(), new TypeReference<List<AdminCoupon>>() {});
                return Optional.of(coupons);
            } else {
                System.err.println("Error listing coupons: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error listing coupons: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error listing coupons: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public Optional<AdminCoupon> getCouponDetails(Integer couponId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/coupons/" + couponId))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                AdminCoupon coupon = objectMapper.readValue(response.body(), AdminCoupon.class);
                return Optional.of(coupon);
            } else {
                System.err.println("Error getting coupon details: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting coupon details: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting coupon details: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<AdminCoupon> updateCoupon(Integer couponId, CouponCreateUpdateRequest couponRequest) {
        try {
            String jsonBody = objectMapper.writeValueAsString(couponRequest);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/coupons/" + couponId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                AdminCoupon updatedCoupon = objectMapper.readValue(response.body(), AdminCoupon.class);
                return Optional.of(updatedCoupon);
            } else {
                System.err.println("Error updating coupon: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error updating coupon: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error updating coupon: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean deleteCoupon(Integer couponId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/coupons/" + couponId))
                    .header("Content-Type", "application/json")
                    .DELETE())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error deleting coupon: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error deleting coupon: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Optional<List<FoodItem>> getFoodItems() {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/fooditems"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<FoodItem> foodItems = objectMapper.readValue(response.body(), new TypeReference<List<FoodItem>>() {});
                return Optional.of(foodItems);
            } else {
                System.err.println("Error getting food items for admin: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting food items for admin: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting food items for admin: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }
}
