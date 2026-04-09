package com.healthy.healthy;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class HealthyApplication {
    private static ConfigurableApplicationContext context;

    public static void main(String[] args) {
        // HAPUS SpringApplication.run dari sini!
        // Biarkan JavaFXLauncher yang menyalakan Spring-nya nanti.
        Application.launch(JavaFXLauncher.class, args);
    }

    public static void setContext(ConfigurableApplicationContext ctx) {
        context = ctx;
    }

    public static ConfigurableApplicationContext getContext() {
        return context;
    }
}