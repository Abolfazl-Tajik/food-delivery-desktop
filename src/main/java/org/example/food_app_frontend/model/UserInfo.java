package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserInfo {
    private String id;
    private String full_name;
    private String phone;
    private String email;
    private String role;
    private String address;
    private String profileImageBase64;
    private BankInfo bank_info;
    @JsonCreator
    public UserInfo(@JsonProperty("id") String id,
                    @JsonProperty("full_name") String full_name
                    ,@JsonProperty("phone") String phone
                    ,@JsonProperty("email") String email
                    ,@JsonProperty("role") String role
                    ,@JsonProperty("address") String address
                    ,@JsonProperty("profileImageBase64") String profileImageBase64
                    ,@JsonProperty("bank_info") BankInfo bank_info)
    {
        this.id = id;
        this.full_name = full_name;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.address = address;
        this.profileImageBase64 = profileImageBase64;
        this.bank_info = bank_info;
    }
}
