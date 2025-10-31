package com.momofigures.vista;

import com.momofigures.controlador.RegistroControlador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class RegistroFXControlador {

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmarPassword;
    @FXML private Label lblMensajeError;
    
    private final RegistroControlador registroControlador = new RegistroControlador();

    @FXML
    private void handleRegistro() {
        lblMensajeError.setText("");

        String nombre = txtNombre.getText();
        String apellido = txtApellido.getText();
        String telefono = txtTelefono.getText();
        String email = txtEmail.getText();
        String password = txtPassword.getText();
        String confirmarPassword = txtConfirmarPassword.getText();

        // Validaciones básicas de Interfaz
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmarPassword.isEmpty()) {
            lblMensajeError.setText("Por favor, completa todos los campos obligatorios.");
            return;
        }

        if (!password.equals(confirmarPassword)) {
            lblMensajeError.setText("Las contraseñas no coinciden.");
            return;
        }
        
        if (password.length() < 6) {
            lblMensajeError.setText("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        // Llama a la capa de control para el registro
        int idNuevoUsuario = registroControlador.registrarNuevoUsuario(nombre, apellido, telefono, email, password);

        // Maneja el resultado
        if (idNuevoUsuario > 0) {
            // Registro exitoso
            mostrarMensajeExito("¡Registro Exitoso!", "Tu cuenta ha sido creada. ID: " + idNuevoUsuario);
            navegarALogin(); // Redirige al usuario para que inicie sesión
        } else if (idNuevoUsuario == -1) {
             // Fallo en la BD
             lblMensajeError.setText("El correo electrónico ya está registrado o hay un error de conexión.");
        } else {
             lblMensajeError.setText("Error al registrar. Intenta con otro correo.");
        }
    }
    
    @FXML
    private void navegarALogin() {
        try {
            Stage stage = (Stage) lblMensajeError.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
            Parent loginRoot = loader.load();
            stage.getScene().setRoot(loginRoot); 
            stage.setTitle("EMPRESA MOMO - Iniciar Sesión");
        } catch (IOException e) {
            System.err.println("Error al cargar la vista de Login: " + e.getMessage());
        }
    }
    
    private void mostrarMensajeExito(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}