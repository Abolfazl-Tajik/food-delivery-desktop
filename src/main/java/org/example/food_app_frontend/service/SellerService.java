package org.example.food_app_frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.food_app_frontend.model.FoodItem;
import org.example.food_app_frontend.model.Restaurant;
import org.example.food_app_frontend.model.Menu;
import org.example.food_app_frontend.response.RestaurantListResponse;
import org.example.food_app_frontend.util.AuthManager;
import org.example.food_app_frontend.model.SellerOrderData;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class SellerService {
    private static final HttpClient httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).build();
    private static final String BASE_URL = "http://127.0.0.1:" + System.getenv().getOrDefault("PORT", "8080");
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static SellerService instance;

    public SellerService() {
        objectMapper.registerModule(new JavaTimeModule());
    }

    public static SellerService getInstance() {
        if (instance == null) {
            instance = new SellerService();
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


    public Optional<List<Restaurant>> getMyRestaurants() {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/mine"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                RestaurantListResponse listResponse = objectMapper.readValue(response.body(), RestaurantListResponse.class);
                List<Restaurant> restaurants = listResponse.getRestaurants().stream()
                        .map(rResponse -> {
                            Restaurant r = new Restaurant();
                            r.setId(Long.valueOf(rResponse.getId()));
                            r.setName(rResponse.getName());
                            r.setAddress(rResponse.getAddress());
                            r.setPhone(rResponse.getPhone());
                            r.setLogoBase64(rResponse.getLogoBase64());
                            r.setTax_fee(rResponse.getTaxFee());
                            r.setAdditional_fee(rResponse.getAdditionalFee());
                            r.setSeller_id(rResponse.getSellerId());
                            r.setActive(rResponse.getActive());
                            return r;
                        })
                        .collect(Collectors.toList());
                return Optional.of(restaurants);
            } else {
                System.err.println("Error getting my restaurants: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting my restaurants: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting my restaurants: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<Restaurant> createRestaurant(Restaurant restaurant) {
        try {
            String requestBody = objectMapper.writeValueAsString(restaurant);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Restaurant createdRestaurant = objectMapper.readValue(response.body(), Restaurant.class);
                return Optional.of(createdRestaurant);
            } else {
                System.err.println("Error creating restaurant: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error creating restaurant: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error creating restaurant: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<Restaurant> updateRestaurant(Integer restaurantId, Restaurant restaurantData) {
        try {
            String requestBody = objectMapper.writeValueAsString(restaurantData);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                Restaurant updatedRestaurant = objectMapper.readValue(response.body(), Restaurant.class);
                return Optional.of(updatedRestaurant);
            } else {
                System.err.println("Error updating restaurant: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error updating restaurant: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error updating restaurant: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<FoodItem> addFoodItem(Integer restaurantId, FoodItem foodItem) {
        try {
            String requestBody = objectMapper.writeValueAsString(foodItem);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/item"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                FoodItem createdFoodItem = objectMapper.readValue(response.body(), FoodItem.class);
                return Optional.of(createdFoodItem);
            } else {
                System.err.println("Error adding food item: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error adding food item: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error adding food item: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<FoodItem> updateFoodItem(Integer restaurantId, Long foodItemId, FoodItem foodItemData) {
        try {
            String requestBody = objectMapper.writeValueAsString(foodItemData);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/item/" + foodItemId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                FoodItem updatedFoodItem = objectMapper.readValue(response.body(), FoodItem.class);
                return Optional.of(updatedFoodItem);
            } else {
                System.err.println("Error updating food item: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error updating food item: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error updating food item: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean deleteFoodItem(Integer restaurantId, Long foodItemId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/item/" + foodItemId))
                    .header("Content-Type", "application/json")
                    .DELETE())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error deleting food item: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error deleting food item: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Optional<List<FoodItem>> getFoodItemsForRestaurant(Integer restaurantId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/items"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<FoodItem> foodItems = objectMapper.readValue(response.body(), new TypeReference<List<FoodItem>>() {
                });
                return Optional.of(foodItems);
            } else {
                System.err.println("Error getting food items for restaurant: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error getting food items: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("Unexpected error getting food items: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<List<Menu>> getMenusByRestaurantId(Integer restaurantId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menus"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                List<Menu> menus = objectMapper.readValue(response.body(), new TypeReference<List<Menu>>() {
                });
                return Optional.of(menus);
            } else {
                System.err.println("خطا در دریافت منوها: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در دریافت منوها: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در دریافت منوها: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public boolean createMenu(Integer restaurantId, String menuTitle) {
        try {
            Map<String, String> requestData = Map.of("title", menuTitle);
            String requestBody = objectMapper.writeValueAsString(requestData);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menu"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در ایجاد منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در ایجاد منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMenu(Integer restaurantId, String menuTitle) {
        try {
            String encodedMenuTitle = URLEncoder.encode(menuTitle, StandardCharsets.UTF_8.toString());
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menu/" + encodedMenuTitle))
                    .header("Content-Type", "application/json")
                    .DELETE())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در حذف منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در حذف منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Optional<List<FoodItem>> getFoodsByMenuTitleAndRestaurantId(Integer restaurantId, String menuTitle) {
        try {
            String encodedMenuTitle = URLEncoder.encode(menuTitle, StandardCharsets.UTF_8.toString());
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menu/" + encodedMenuTitle + "/items"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                List<FoodItem> foodItems = objectMapper.readValue(response.body(), new TypeReference<List<FoodItem>>() {
                });
                return Optional.of(foodItems);
            } else {
                System.err.println("خطا در دریافت آیتم‌های غذا برای منو: " + response.statusCode() + " - " + response.body());
                return Optional.empty();
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در دریافت آیتم‌های غذا برای منو: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در دریافت آیتم‌های غذا برای منو: " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }


    public boolean addItemToMenu(Integer restaurantId, String menuTitle, Long foodItemId) {
        try {
            String encodedMenuTitle = URLEncoder.encode(menuTitle, StandardCharsets.UTF_8.toString());
            Map<String, Long> requestData = Map.of("item_id", foodItemId);
            String requestBody = objectMapper.writeValueAsString(requestData);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menu/" + encodedMenuTitle))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در افزودن آیتم به منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در افزودن آیتم به منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public boolean deleteItemFromMenu(Integer restaurantId, String menuTitle, Long foodItemId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/menu/" + menuTitle + "/" + foodItemId))
                    .header("Content-Type", "application/json")
                    .DELETE())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("خطای شبکه/همزمانی در حذف آیتم از منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("خطای غیرمنتظره در حذف آیتم از منو: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public Optional<List<SellerOrderData>> getOrdersForRestaurant(Integer restaurantId) {
        try {
            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/" + restaurantId + "/orders"))
                    .header("Content-Type", "application/json")
                    .GET())
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


            if (response.statusCode() == 200) {
                List<SellerOrderData> orders = objectMapper.readValue(response.body(), new TypeReference<List<SellerOrderData>>() {});
                return Optional.of(orders);
            } else {
                System.err.println("Error getting orders for restaurant: " + response.statusCode() + " - " + response.body());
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

    public boolean updateOrderStatus(Long orderId, String newStatus) {
        try {
            Map<String, String> requestData = Map.of("status", newStatus);
            String requestBody = objectMapper.writeValueAsString(requestData);

            HttpRequest request = addAuthHeader(HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/restaurants/orders/" + orderId))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;
        } catch (IOException | InterruptedException e) {
            System.err.println("Network/Concurrency error updating order status: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Unexpected error updating order status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}