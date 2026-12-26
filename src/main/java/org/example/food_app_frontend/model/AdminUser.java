package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminUser {
    private Long id;
    @JsonProperty("full_name")
    private String fullName;
    private String phone;
    private String email;
    private UserRole role;
    private String address;
    private UserStatus status; // اضافه شده برای مدیریت وضعیت کاربر

    public AdminUser() {}

    public AdminUser(Long id, String fullName, String phone, String email, UserRole role, String address, UserStatus status) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.address = address;
        this.status = status;
    }
}