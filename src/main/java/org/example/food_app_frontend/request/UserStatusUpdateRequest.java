package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserStatusUpdateRequest {
    private String status;

    public UserStatusUpdateRequest(String status) {
        this.status = status;
    }
}