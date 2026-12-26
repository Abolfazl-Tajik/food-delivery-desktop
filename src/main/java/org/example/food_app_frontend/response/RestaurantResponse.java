package org.example.food_app_frontend.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestaurantResponse {
    private Integer id;
    private String name;
    private String address;
    private String phone;
    @JsonProperty("logo_base64")
    private String logoBase64;
    @JsonProperty("tax_fee")
    private Integer taxFee;
    @JsonProperty("additional_fee")
    private Integer additionalFee;
    @JsonProperty("seller_id")
    private Long sellerId;
    private Boolean active;

    public RestaurantResponse() {}

    @Override
    public String toString() {
        return name;
    }
}