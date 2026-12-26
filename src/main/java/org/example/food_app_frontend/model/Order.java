package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Order {
    private Long id;
    private Integer totalPrice;
    private String status;
    private Restaurant restaurant;
    private UserInfo user;
    private Long courierId;
    private LocalDateTime orderTime;
    private LocalDateTime updatedAt;



    public Order() {}

    public Order(Long id, Integer totalPrice, String status, Restaurant restaurant, UserInfo user, Long courierId, LocalDateTime orderTime, LocalDateTime updatedAt) {
        this.id = id;
        this.totalPrice = totalPrice;
        this.status = status;
        this.restaurant = restaurant;
        this.user = user;
        this.courierId = courierId;
        this.orderTime = orderTime;
        this.updatedAt = updatedAt;
    }
}
