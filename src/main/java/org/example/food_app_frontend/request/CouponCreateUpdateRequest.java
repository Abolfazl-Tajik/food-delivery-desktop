package org.example.food_app_frontend.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.example.food_app_frontend.model.CouponType;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CouponCreateUpdateRequest {
    @JsonProperty("coupon_code") // Keep as "coupon_code" for request
    private String couponCode;
    private CouponType type;
    private Double value;
    @JsonProperty("min_price") // Keep as "min_price" for request
    private Integer minPrice;
    @JsonProperty("user_count") // Keep as "user_count" for request
    private Integer userCount;
    @JsonProperty("start_date") // Keep as "start_date" for request
    private String startDate;
    @JsonProperty("end_date")   // Keep as "end_date" for request
    private String endDate;

    public CouponCreateUpdateRequest() {}

    public CouponCreateUpdateRequest(String couponCode, CouponType type, Double value, Integer minPrice, Integer userCount, String startDate, String endDate) {
        this.couponCode = couponCode;
        this.type = type;
        this.value = value;
        this.minPrice = minPrice;
        this.userCount = userCount;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
