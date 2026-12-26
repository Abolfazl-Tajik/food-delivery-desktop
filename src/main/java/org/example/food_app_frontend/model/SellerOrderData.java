package org.example.food_app_frontend.model; // می‌توانید یک پکیج جدید مثل .model.seller_models ایجاد کنید

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors; // برای استفاده در متد تبدیل

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true) // برای نادیده گرفتن فیلدهای اضافی که در این مدل تعریف نشده‌اند
public class SellerOrderData { // نام جدید برای مدل سفارشات در بخش فروشنده
    private Long id; // مطابق با OrderResponse بک‌اند (قبلا int بود اما در SellerService به Long تبدیل می‌کردیم)
    @JsonProperty("delivery_address")
    private String deliveryAddress;
    @JsonProperty("customer_id")
    private Integer customerId; // تغییر نام برای خوانایی
    @JsonProperty("vendor_id")
    private Integer vendorId; // تغییر نام برای خوانایی
    private List<SellerOrderItemData> items; // لیست آیتم‌های سفارش (از مدل جدید خودمان)
    @JsonProperty("raw_price")
    private Long rawPrice;
    @JsonProperty("tax_fee")
    private Integer taxFee;
    @JsonProperty("additional_fee")
    private Integer additionalFee;
    @JsonProperty("courier_fee")
    private Integer courierFee;
    @JsonProperty("pay_price")
    private Double payPrice;
    @JsonProperty("courier_id")
    private Integer courierId;
    private SellerOrderStatus status;
    @JsonProperty("created_at")
    private String createdAt;
    @JsonProperty("updated_at")
    private String updatedAt;

    public SellerOrderData() {}

}