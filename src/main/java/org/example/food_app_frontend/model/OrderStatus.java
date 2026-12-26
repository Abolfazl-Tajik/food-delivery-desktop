package org.example.food_app_frontend.model; // Or your equivalent model package

import com.fasterxml.jackson.annotation.JsonProperty;

public enum OrderStatus {

    @JsonProperty("SUBMITTED") SUBMITTED,
    @JsonProperty("UNPAID_AND_CANCELLED") UNPAID_AND_CANCELLED,
    @JsonProperty("WAITING_VENDOR") WAITING_VENDOR,
    @JsonProperty("CANCELED") CANCELED,
    @JsonProperty("FINDING_COURIER") FINDING_COURIER,
    @JsonProperty("ON_THE_WAY") ON_THE_WAY,
    @JsonProperty("COMPLETED") COMPLETED;
}