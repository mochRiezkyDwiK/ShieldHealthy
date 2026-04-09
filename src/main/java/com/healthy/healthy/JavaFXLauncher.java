package com.healthy.healthy;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFXLauncher extends Application {
    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        // Nyalakan Spring di sini
        this.context = new SpringApplicationBuilder(HealthyApplication.class).run();
        // Kasih tau HealthyApplication kalau kuncinya ada di sini
        HealthyApplication.setContext(this.context);
    }

    @Override
    public void start(Stage primaryStage) {
        context.publishEvent(new StageReadyEvent(primaryStage));
    }

    @Override
    public void stop() {
        context.close();
        Platform.exit();
    }
}