package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfile {

    private long id;

    @JsonProperty("full_name")
    private String full_name;

    private String phone;
    private String email;
    private String role;
    private String address;

    @JsonProperty("profileImageBase64")
    private String profileImageBase64;

    @JsonProperty("bank_info")
    private BankInfo bankInfo;
    public UserProfile() {
    }

}
