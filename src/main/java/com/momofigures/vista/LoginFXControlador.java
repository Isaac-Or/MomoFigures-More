package com.momofigures.vista;

import com.momofigures.controlador.LoginControlador;
import com.momofigures.utiles.Hasher;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(LoginFXControlador.class);

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensajeError;
    
    private final LoginControlador loginControlador = new LoginControlador();

    @FXML
    private void handleLogin() {
        String email = txtEmail.getText();
        String password = txtPassword.getText();
        
        if (email.isEmpty() || password.isEmpty()) {
            lblMensajeError.setText("Por favor, ingresa correo y contraseña.");
            return;
        }

        String passwordHashSimulado = Hasher.hashSimple(password);
        
        boolean exito = loginControlador.intentarLogin(email, passwordHashSimulado);

        if (exito) {
            lblMensajeError.setText("");
            logger.info("Login exitoso. Redirigiendo al Catálogo.");
            navegarAlCatalogo();
        } else {
            lblMensajeError.setText("Credenciales incorrectas o usuario no encontrado.");
        }
    }
    
    @FXML private void handleRegistro() {
            logger.info("Navegando a la vista de Registro...");
            try {
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Registro.fxml"));
            Parent registroRoot = loader.load();
            stage.getScene().setRoot(registroRoot); 
            stage.setTitle("EMPRESA MOMO - Registro de Usuarios");
        } catch (IOException e) {
            logger.error("Error al cargar la vista de Registro: {}", e.getMessage(), e);
        }
    }
    
    @FXML private void handleRecuperar() {
        logger.info("Navegando a la vista de Recuperar Contraseña...");
    }

    private void navegarAlCatalogo() {
        try {
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Catalogo.fxml"));
            Parent catalogoRoot = loader.load();
            stage.getScene().setRoot(catalogoRoot); 
            stage.setTitle("EMPRESA MOMO - Catálogo Principal");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del catálogo: {}", e.getMessage(), e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo cargar la vista principal.");
            alert.showAndWait();
        }
    }
}
