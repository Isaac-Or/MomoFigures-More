package com.momofigures;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            // Carga el archivo FXML
            Parent root = FXMLLoader.load(getClass().getResource("/vista/Catalogo.fxml"));

            Scene scene = new Scene(root, 1200, 800);
            
            primaryStage.setTitle("MomoFigures - Catálogo Principal");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (IOException e) {
            logger.error("Error al cargar el archivo FXML: {}", e.getMessage(), e);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}