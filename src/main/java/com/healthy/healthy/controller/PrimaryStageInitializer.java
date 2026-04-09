package com.healthy.healthy.controller;

import com.healthy.healthy.HealthyApplication;
import com.healthy.healthy.StageReadyEvent;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.springframework.context.ApplicationListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
public class PrimaryStageInitializer implements ApplicationListener<StageReadyEvent> {

    @Override
    public void onApplicationEvent(@NonNull StageReadyEvent event) {
        try {
            Stage stage = event.getStage();
            
            // 1. Load Splash Screen
            FXMLLoader loader = new FXMLLoader(new ClassPathResource("fxml/splash.fxml").getURL());
            loader.setControllerFactory(HealthyApplication.getContext()::getBean);
            Parent root = loader.load();
            
            SplashController controller = loader.getController();
            
            stage.initStyle(StageStyle.UNDECORATED); 
            stage.setScene(new Scene(root));
            stage.show();

            // 2. Jalankan Loading & OTOMATIS PINDAH
            new Thread(() -> {
                try {
                    for (int i = 0; i <= 100; i++) {
                        double progress = i / 100.0;
                        Platform.runLater(() -> controller.setProgress(progress));
                        Thread.sleep(30); 
                    }

                    // KUNCI PINDAH HALAMAN ADA DI SINI:
                    Platform.runLater(() -> {
    try {
        // Load Login FXML
        FXMLLoader loginLoader = new FXMLLoader(new ClassPathResource("fxml/login.fxml").getURL());
        
        // PASTIKAN BARIS INI ADA: Ini jembatan antara FXML dan Spring Service
        loginLoader.setControllerFactory(HealthyApplication.getContext()::getBean);
        
        Parent loginRoot = loginLoader.load();
        
        // ✅ PENTING: Stage configuration untuk responsive & full-screen
        Scene loginScene = new Scene(loginRoot, 1200, 700); // Set ukuran awal yang besar
        loginScene.getStylesheets().add("css/modern_style.css"); // Load modern theme
        
        stage.setScene(loginScene);
        stage.setTitle("Shield Health - Hospital Management System");
        stage.setResizable(true); // Boleh di-resize ✅
        stage.setWidth(1200);
        stage.setHeight(700);
        stage.setMinWidth(1000); // Minimum ukuran agar tetap readable
        stage.setMinHeight(600);
        stage.centerOnScreen();
        
    } catch (Exception e) {
        // LIHAT DI TERMINAL: Kalau stuck, biasanya error muncul di sini
        System.err.println("Gagal pindah ke halaman login karena: " + e.getMessage());
        e.printStackTrace(); 
    }
});

                } catch (Exception e) { e.printStackTrace(); }
            }).start();

        } catch (Exception e) { e.printStackTrace(); }
    }
}