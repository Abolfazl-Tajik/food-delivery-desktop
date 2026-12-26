package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminTransaction {
    private Long id;
    @JsonProperty("order_id")
    private Integer orderId;
    @JsonProperty("user_id")
    private Integer userId;
    private TransactionMethod method; // از enum جدید استفاده می‌کنیم
    private double amount;
    private LocalDateTime date;
    private TransactionStatus status; // از enum جدید استفاده می‌کنیم

    public AdminTransaction() {}

    public AdminTransaction(Long id, Integer orderId, Integer userId, TransactionMethod method, double amount, LocalDateTime date, TransactionStatus status) {
        this.id = id;
        this.orderId = orderId;
        this.userId = userId;
        this.method = method;
        this.amount = amount;
        this.date = date;
        this.status = status;
    }

}