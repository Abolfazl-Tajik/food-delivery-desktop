package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public enum SellerOrderStatus { // نام جدید برای Enum وضعیت سفارش در بخش فروشنده

    @JsonProperty("SUBMITTED") SUBMITTED("ثبت شده"),
    @JsonProperty("UNPAID_AND_CANCELLED") UNPAID_AND_CANCELLED("پرداخت نشده و لغو شده"),
    @JsonProperty("WAITING_VENDOR") WAITING_VENDOR("در انتظار تأیید رستوران"),
    @JsonProperty("CANCELLED") CANCELLED("لغو شده"), // املای صحیح (دو L)
    @JsonProperty("FINDING_COURIER") FINDING_COURIER("در حال یافتن پیک"),
    @JsonProperty("ON_THE_WAY") ON_THE_WAY("در حال ارسال"), // طبق Enum شما
    @JsonProperty("COMPLETED") COMPLETED("تکمیل شده"); // طبق Enum شما

    private final String displayName;

    SellerOrderStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}