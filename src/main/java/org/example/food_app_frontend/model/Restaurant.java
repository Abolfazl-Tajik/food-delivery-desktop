package org.example.food_app_frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Restaurant {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String logoBase64;
    private Integer tax_fee;
    private Integer additional_fee;
    private Boolean active;
    private Long seller_id;

    public Restaurant() {}

    public Restaurant(Long id, String name, String address, String phone, String logoBase64,
                      Integer tax_fee, Integer additional_fee, Boolean active, Long seller_id) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.logoBase64 = logoBase64;
        this.tax_fee = tax_fee;
        this.additional_fee = additional_fee;
        this.active = active;
        this.seller_id = seller_id;
    }

    // این دو متد را به کلاس Restaurant.java خود اضافه کنید

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Restaurant that = (Restaurant) o;
        // دو رستوران زمانی برابر هستند که ID آنها برابر باشد
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        // hashCode باید بر اساس همان فیلدی باشد که در equals استفاده شده
        return Objects.hash(id);
    }
    @Override
    public String toString() {
        // اگر نام رستوران null باشد، یک متن جایگزین نمایش بده
        if (name == null) {
            return "رستوران نامشخص";
        }
        return this.name;
    }


}