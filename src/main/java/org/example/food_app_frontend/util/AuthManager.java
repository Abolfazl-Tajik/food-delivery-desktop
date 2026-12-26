package org.example.food_app_frontend.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.food_app_frontend.ViewManager;
import java.io.IOException;
import java.util.*;

public class AuthManager {
    private static volatile String sessionToken;
    private static volatile String fullName;

    public static void login(String token, String name) {
        sessionToken = token;
        fullName = name;
    }

    public static void logout() {
        sessionToken = null;
        fullName = null;
    }

    public static String getToken() { return sessionToken; }
    public static boolean isLoggedIn() { return sessionToken != null; }
    public static String getUserNameFromToken() { return fullName; }

    public static void closeAllAndOpen(String fxmlPath, String title) {
        try {
            // ۱. یک کپی از لیست تمام پنجره‌های باز تهیه می‌کنیم
            List<Window> openStages = new ArrayList<>(Stage.getWindows());

            // ۲. تمام پنجره‌های موجود در لیست را می‌بندیم
            for (Window window : openStages) {
                window.hide(); // استفاده از hide() یا ((Stage) window).close()
            }

            // ۳. صفحه جدید را بارگذاری و نمایش می‌دهیم
            Parent root = FXMLLoader.load(Objects.requireNonNull(ViewManager.class.getResource(fxmlPath)));
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            System.err.println("Failed to load FXML file: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
