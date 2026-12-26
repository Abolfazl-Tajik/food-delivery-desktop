package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Coupon {

    private long id;
    private String couponCode;
    private String type;
    private double value;
    private int minPrice;
    private int userCount;
    private String startDate;
    private String endDate;

}