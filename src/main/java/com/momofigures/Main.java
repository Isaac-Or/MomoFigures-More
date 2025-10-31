package com.momofigures;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class Main extends Application {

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
            e.printStackTrace();
            System.err.println("Error al cargar el archivo FXML: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}