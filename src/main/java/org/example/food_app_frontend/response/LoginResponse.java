package org.example.food_app_frontend.response;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.food_app_frontend.model.UserInfo;

@NoArgsConstructor // این خط را اضافه کنید
@Getter
@Setter
public class LoginResponse {
    private String message;
    private String token;
    private UserInfo user;

    @JsonCreator
    public LoginResponse(@JsonProperty("message") String message, @JsonProperty("token") String token, @JsonProperty("user") UserInfo user) {
        this.message = message;
        this.token = token;
        this.user = user;
    }
}
