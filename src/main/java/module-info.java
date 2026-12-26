module org.example.food_app_frontend {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires static lombok;
    requires java.desktop;

    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.fasterxml.jackson.databind;


    // دسترسی FXML
    opens org.example.food_app_frontend to javafx.fxml;

    // دسترسی Jackson به پکیج‌ها
    opens org.example.food_app_frontend.response to com.fasterxml.jackson.databind;
    opens org.example.food_app_frontend.model to com.fasterxml.jackson.databind;
    opens org.example.food_app_frontend.request to com.fasterxml.jackson.databind;

    // اکسپورت پکیج‌های ضروری
    exports org.example.food_app_frontend;
    exports org.example.food_app_frontend.response;
    exports org.example.food_app_frontend.model;
    exports org.example.food_app_frontend.request;
    exports org.example.food_app_frontend.service;
    opens org.example.food_app_frontend.service to com.fasterxml.jackson.databind, javafx.fxml;
}