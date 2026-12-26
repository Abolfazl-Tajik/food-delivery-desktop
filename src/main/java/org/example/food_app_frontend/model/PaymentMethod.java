package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PaymentMethod {
    @JsonProperty("WALLET")
    WALLET,

    @JsonProperty("ONLINE")
    ONLINE;
}