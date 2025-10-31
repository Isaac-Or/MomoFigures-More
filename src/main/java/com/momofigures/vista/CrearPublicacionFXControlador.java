package com.momofigures.vista;

import com.momofigures.dao.impl.ForoDAOImpl;
import com.momofigures.modelo.Foro;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CrearPublicacionFXControlador {

    @FXML private TextField txtTitulo;
    @FXML private TextArea txtContenido;
    @FXML private Label lblMensajeError;
    
    private final ForoDAOImpl foroDAO = new ForoDAOImpl();

    @FXML
    private void handlePublicar() {
        lblMensajeError.setText("");

        String titulo = txtTitulo.getText();
        String contenido = txtContenido.getText();
        int idUsuario = SesionUsuario.getInstancia().getIdUsuario();
        
        // Validaciones
        if (!SesionUsuario.getInstancia().isLogueado() || idUsuario == -1) {
            lblMensajeError.setText("Error: Debes estar logueado para publicar.");
            return;
        }
        if (titulo.isEmpty() || contenido.isEmpty() || titulo.length() < 5) {
            lblMensajeError.setText("Por favor, ingresa un título y contenido válidos.");
            return;
        }

        // Crea el objeto Publicacion
        Foro nuevaPublicacion = new Foro();
        nuevaPublicacion.setIdUsuario(idUsuario);
        nuevaPublicacion.setTitulo(titulo);
        nuevaPublicacion.setContenido(contenido);

        // Llama al DAO
        int idGenerado = foroDAO.crearPublicacion(nuevaPublicacion);

        if (idGenerado > 0) {
            mostrarAlerta("Éxito", "Tu publicación ha sido creada con ID: " + idGenerado, Alert.AlertType.INFORMATION);
            handleCancelar(); // Cierra la ventana
        } else {
            lblMensajeError.setText("Fallo al crear la publicación. Intenta de nuevo.");
        }
    }
    
    @FXML
    private void handleCancelar() {
        Stage stage = (Stage) txtTitulo.getScene().getWindow();
        stage.close();
    }
    
    private void mostrarAlerta(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}