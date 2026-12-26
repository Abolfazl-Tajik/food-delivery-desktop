package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminCoupon {
    private Integer id;
    @JsonProperty("couponCode")
    private String couponCode;
    private CouponType type;
    private Double value;
    @JsonProperty("minPrice")
    private Integer minPrice;
    @JsonProperty("userCount")
    private Integer userCount;
    @JsonProperty("startDate")
    private LocalDate startDate;
    @JsonProperty("endDate")
    private LocalDate endDate;
    private boolean active;
    @JsonProperty("timesUsed")
    private Integer timesUsed;

    public AdminCoupon() {}

    public AdminCoupon(Integer id, String couponCode, CouponType type, Double value, Integer minPrice, Integer userCount, LocalDate startDate, LocalDate endDate, boolean active, Integer timesUsed) {
        this.id = id;
        this.couponCode = couponCode;
        this.type = type;
        this.value = value;
        this.minPrice = minPrice;
        this.userCount = userCount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
        this.timesUsed = timesUsed;
    }
}
