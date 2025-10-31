package com.momofigures.vista;

import com.momofigures.dao.impl.ForoDAOImpl;
import com.momofigures.modelo.Foro;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CrearPublicacionFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(CrearPublicacionFXControlador.class);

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
            logger.warn("Intento de publicación sin sesión activa o ID de usuario inválido.");
            lblMensajeError.setText("Error: Debes estar logueado para publicar.");
            return;
        }
        if (titulo.isEmpty() || contenido.isEmpty() || titulo.length() < 5) {
            logger.warn("Publicación rechazada: Título o contenido inválido.");
            lblMensajeError.setText("Por favor, ingresa un título y contenido válidos (mínimo 5 caracteres para el título).");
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
            logger.info("Publicación creada exitosamente. ID: {}", idGenerado);
            mostrarAlerta("Éxito", "Tu publicación ha sido creada con ID: " + idGenerado, Alert.AlertType.INFORMATION);
            handleCancelar(); // Cierra la ventana
        } else {
            logger.error("Fallo al crear la publicación en la capa DAO.");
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