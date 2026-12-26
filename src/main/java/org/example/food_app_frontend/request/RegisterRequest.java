package org.example.food_app_frontend.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String full_name;
    private String phone;
    private String email;
    private String password;
    private String role;
    private String address;


    public RegisterRequest(String full_name, String phone, String email, String password, String role, String address) {
        this.full_name = full_name;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = role;
        this.address = address;
    }
}
