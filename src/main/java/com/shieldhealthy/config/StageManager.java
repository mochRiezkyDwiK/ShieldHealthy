package com.shieldhealthy.config;

import com.shieldhealthy.ShieldHealthyApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

@Component
public class StageManager {

    private Stage primaryStage;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle("Shield Health - Hospital Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
    }

    public void switchScene(String fxmlName) {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/" + fxmlName + ".fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find FXML: /fxml/" + fxmlName + ".fxml");
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            ConfigurableApplicationContext ctx = ShieldHealthyApplication.getSpringContext();
            loader.setControllerFactory(ctx::getBean);
            Parent root = loader.load();
            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/css/styles.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load scene: " + fxmlName, e);
        }
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}
