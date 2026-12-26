# Food Delivery Desktop

A Persian JavaFX client for ordering food, managing restaurant menus and tracking deliveries. Built as a two-person university project inspired by Snappfood. This independent demo connects to our [Java backend](https://github.com/Abolfazl-Tajik/food-delivery-api).

**Java 21 · JavaFX 21 · FXML · CSS · Jackson · Maven**

![Buyer dashboard showing food categories, restaurant cards and favorite buttons](docs/dashboard.png)

*The running desktop client, connected to a local API with six fictional restaurants. A new database starts empty.*

## From sign-in to checkout

![Persian sign-in screen with phone and password fields](docs/signin.png)

The login response selects one of four dashboards. The app keeps the session token in memory. Restarting the backend requires signing in again.

| Role | Main screens |
| --- | --- |
| Buyer | Restaurant search, menus, favorites, cart, checkout, wallet and reviews |
| Seller | Restaurant details, dishes, menus and incoming orders |
| Courier | Delivery dashboard |
| Admin | Users, orders, transactions and coupons |

## Run both applications

Use a desktop environment, Git, Maven 3.8+ and a JDK with Java 21 support. Tested on Windows with JDK 23. Maven downloads JavaFX and its native libraries on the first run.

**Terminal 1 — API**

```sh
git clone https://github.com/Abolfazl-Tajik/food-delivery-api.git
cd food-delivery-api
mvn compile exec:java
```

Wait for [the health check](http://127.0.0.1:8080/health) to return `{"status":"ok"}`. Keep this terminal running.

**Terminal 2 — Desktop**

```sh
git clone https://github.com/Abolfazl-Tajik/food-delivery-desktop.git
cd food-delivery-desktop
mvn javafx:run
```

If port 8080 is busy, set the same `PORT` in both terminals before starting the programs. For example, use `$env:PORT = "8090"` in PowerShell.

### اولین ورود

«ثبت نام» را انتخاب کنید و با نقش «خریدار» یک حساب آزمایشی بسازید. پس از ورود، اگر هنوز رستورانی ثبت نشده باشد، بخش پیشنهادها خالی است. برای اضافه کردن رستوران، حساب فروشنده باید ابتدا توسط مدیر تأیید شود.

Use fictional details, including a phone number in the format `09xxxxxxxxx`. See [API configuration](https://github.com/Abolfazl-Tajik/food-delivery-api#local-configuration) for initial admin setup. Wallet payments are simulated.

## What we verified

Against [API revision 6105369](https://github.com/Abolfazl-Tajik/food-delivery-api/commit/6105369), the buyer flow loaded six restaurant cards. The client services found a restaurant by its Persian name, added and removed a favorite, topped up the wallet by 300 and paid 215 for an order. The resulting history contained two transactions and one order, even though the dish had no keywords.

This check used a temporary SQLite database. The screenshots are JavaFX scene captures from that run. Seller, courier and admin workflows still need end-to-end testing.

## Explore the code

- [FXML views](src/main/resources/org/example/food_app_frontend) define the layout of 28 screens and reusable components.
- [Controllers](src/main/java/org/example/food_app_frontend) handle events and navigation.
- [Services](src/main/java/org/example/food_app_frontend/service) send HTTP requests and map JSON responses with Jackson.

## Authors

[Abolfazl Tajik](https://github.com/Abolfazl-Tajik) and [Mohammad Hadi Abkar](https://github.com/MHadiab) built this project together at Amirkabir University of Technology. Abolfazl contributed to the seller dashboard, restaurant and menu management, and admin order and coupon screens.

This repository contains the shared client source in a clean snapshot. Original development history, local credentials and unrelated files are excluded.
