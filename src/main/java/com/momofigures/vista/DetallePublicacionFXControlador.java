package com.momofigures.vista;

import com.momofigures.dao.ForoDAO;
import com.momofigures.dao.impl.ForoDAOImpl;
import com.momofigures.modelo.Foro;
import com.momofigures.modelo.Respuesta;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DetallePublicacionFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(DetallePublicacionFXControlador.class);

    @FXML private Label lblTitulo;
    @FXML private Label lblContenido;
    @FXML private Label lblMetadata;
    @FXML private VBox vboxComentarios;
    @FXML private TextArea txtComentario;
    @FXML private Label lblMensajeError;
    
    private final ForoDAO foroDAO = new ForoDAOImpl();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private int idPublicacionActual;
    

     // Método llamado por ForoFXControlador para cargar el tema al navegar.
     
    public void cargarPublicacion(int idPublicacion) {
        this.idPublicacionActual = idPublicacion;
        
        Foro tema = foroDAO.obtenerPublicacionPorId(idPublicacion); 
        
        if (tema != null) {
            // Mostrar detalles del tema
            lblTitulo.setText(tema.getTitulo());
            lblContenido.setText(tema.getContenido());
            lblMetadata.setText("Publicado por " + tema.getNombreUsuario() + 
                               " el " + tema.getFechaPublicacion().format(FORMATTER));
            
            // Cargar la lista de comentarios
            cargarComentarios(idPublicacion);
        } else {
            lblTitulo.setText("Tema no encontrado.");
            lblContenido.setText("Lo sentimos, esta publicación no existe o fue eliminada.");
        }
    }

    private void cargarComentarios(int idPublicacion) {
        vboxComentarios.getChildren().clear();
        List<Respuesta> respuestas = foroDAO.obtenerRespuestasPorPublicacion(idPublicacion);
        
        if (respuestas != null && !respuestas.isEmpty()) {
            for (Respuesta r : respuestas) {
                vboxComentarios.getChildren().add(crearTarjetaComentario(r));
            }
        } else {
            Label lblVacio = new Label("Sé el primero en comentar.");
            lblVacio.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 10;");
            vboxComentarios.getChildren().add(lblVacio);
        }
    }
    
    
     // Crea la tarjeta visual para cada comentario.
    
    private VBox crearTarjetaComentario(Respuesta r) {
        VBox tarjeta = new VBox(5);
        tarjeta.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-border-color: #34495e; -fx-border-width: 0 0 1 0;");
        
        // Metadata del usuario
        Label lblMeta = new Label(r.getNombreUsuario() + " | " + r.getFechaRespuesta().format(FORMATTER));
        lblMeta.setStyle("-fx-font-weight: bold; -fx-text-fill: #1abc9c; -fx-font-size: 11px;");
        
        // Contenido del comentario
        Label lblCont = new Label(r.getContenido());
        lblCont.setWrapText(true);
        lblCont.setStyle("-fx-text-fill: #ecf0f1;");
        
        tarjeta.getChildren().addAll(lblMeta, lblCont);
        return tarjeta;
    }

    @FXML
    private void handleCrearComentario() {
        lblMensajeError.setText("");
        String contenido = txtComentario.getText().trim();
        
        if (!SesionUsuario.getInstancia().isLogueado()) {
            lblMensajeError.setText("Debes iniciar sesión para comentar.");
            return;
        }
        if (contenido.isEmpty() || idPublicacionActual == 0) {
            lblMensajeError.setText("El comentario no puede estar vacío.");
            return;
        }
        
        Respuesta nuevaRespuesta = new Respuesta();
        nuevaRespuesta.setIdPublicacion(idPublicacionActual);
        nuevaRespuesta.setIdUsuario(SesionUsuario.getInstancia().getIdUsuario());
        nuevaRespuesta.setContenido(contenido);
        
        int idGenerado = foroDAO.crearRespuesta(nuevaRespuesta);
        
        if (idGenerado > 0) {
            txtComentario.clear();
            cargarComentarios(idPublicacionActual); // Recarga la lista
        } else {
            lblMensajeError.setText("Error al publicar el comentario.");
        }
    }
    
    @FXML
    private void regresarAlForo() {
        try {
            Stage stage = (Stage) lblTitulo.getScene().getWindow();
            // Cargar el FXML de la vista principal del Foro
            Parent root = FXMLLoader.load(getClass().getResource("/vista/Foro.fxml"));
            stage.getScene().setRoot(root);
            stage.setTitle("EMPRESA MOMO - Foro");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del Foro: {}", e.getMessage(), e);
        }
    }
    
    @FXML
    private void irAlCarrito() {
        if (!SesionUsuario.getInstancia().isLogueado()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Debes iniciar sesión para ver el carrito.");
            alert.showAndWait();
            return;
        }
        try {
            Stage stage = (Stage) lblTitulo.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/vista/Carrito.fxml"));
            stage.getScene().setRoot(root);
            stage.setTitle("EMPRESA MOMO - Carrito de Compras");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del Carrito: {}", e.getMessage(), e);
        }
    }

    @FXML
    private void regresarAlCatalogo() {
        try {
            Stage stage = (Stage) lblTitulo.getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/vista/Catalogo.fxml"));
            stage.getScene().setRoot(root);
            stage.setTitle("EMPRESA MOMO - Catálogo Principal");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del Catálogo: {}", e.getMessage(), e);
        }
    }
}