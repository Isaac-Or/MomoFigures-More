package com.momofigures.vista;

import com.momofigures.dao.impl.ForoDAOImpl;
import com.momofigures.modelo.Foro;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ForoFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(ForoFXControlador.class);

    @FXML private TabPane tabForo;
    @FXML private VBox listaPublicacionesContainer;
    @FXML private TextField txtBusqueda;

    private final ForoDAOImpl foroDAO = new ForoDAOImpl();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"); 

    @FXML
    public void initialize() {
        // Carga todas las publicaciones al iniciar
        cargarPublicaciones(null);
    }

    
     // Carga el contenido de la pestaña principal
     
    private void cargarPublicaciones(String terminoBusqueda) {
        List<Foro> publicaciones;

        // Obtiene datos del DAO
        if (terminoBusqueda != null && !terminoBusqueda.isEmpty()) {
            publicaciones = foroDAO.buscarPublicaciones(terminoBusqueda);
        } else {
            publicaciones = foroDAO.obtenerUltimasPublicaciones();
        }

        listaPublicacionesContainer.getChildren().clear();

        // Meustra datos o mensaje vacío
        if (publicaciones != null && !publicaciones.isEmpty()) {
            for (Foro p : publicaciones) {
                listaPublicacionesContainer.getChildren().add(crearFilaPublicacion(p));
            }
        } else {
            String mensaje = (terminoBusqueda != null && !terminoBusqueda.isEmpty()) ? 
                             "No se encontraron resultados para '" + terminoBusqueda + "'." : 
                             "No hay temas activos en este foro.";
            
            Label lblVacio = new Label(mensaje);
            lblVacio.setStyle("-fx-text-fill: #bdc3c7; -fx-padding: 10;");
            listaPublicacionesContainer.getChildren().add(lblVacio);
        }
    }

    private HBox crearFilaPublicacion(Foro p) {
        // Contenedor principal de la fila
        HBox fila = new HBox(10); 
        fila.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        fila.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-border-color: #34495e;");

        // Título del tema
        Hyperlink tituloLink = new Hyperlink(p.getTitulo());
        tituloLink.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
        tituloLink.setOnAction(e -> abrirTema(p.getIdPublicacion())); 
        
        // Último Mensaje (Usuario y fecha)
        String meta = p.getNombreUsuario() + " | " + p.getFechaPublicacion().format(FORMATTER);
        Label lblUltimoMensaje = new Label(meta); 
        lblUltimoMensaje.setPrefWidth(150);
        lblUltimoMensaje.setStyle("-fx-text-fill: #bdc3c7;");
        
        // Respuestas
        Label lblRespuestas = new Label(String.valueOf(p.getNumeroRespuestas()));
        lblRespuestas.setPrefWidth(100);
        lblRespuestas.setStyle("-fx-text-fill: #bdc3c7;");

        // Añade elementos a la fila
        fila.getChildren().addAll(tituloLink, new Region(), lblUltimoMensaje, lblRespuestas);
        HBox.setHgrow(tituloLink, javafx.scene.layout.Priority.ALWAYS);

        return fila;
    }

     // Maneja el botón de búsqueda y recarga la lista con el término.
     
    @FXML
    private void handleBuscarPublicaciones() {
        String termino = txtBusqueda.getText().trim();
        cargarPublicaciones(termino);
    }
    
    
     // Abre la ventana modal para crear una nueva publicación.
     
    @FXML
    private void abrirVentanaCreacion() {
        if (!SesionUsuario.getInstancia().isLogueado()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Debes iniciar sesión para crear un nuevo tema.");
            alert.showAndWait();
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/CrearPublicacion.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Nueva Discusión");
            stage.setScene(new Scene(root));
            stage.showAndWait(); 
            
            cargarPublicaciones(null); 

        } catch (Exception e) {
            logger.error("Error al abrir la ventana de creación de publicación: {}", e.getMessage(), e);
        }
    }

    
     // Navega a la vista de detalle de la publicación seleccionada.
     
    private void abrirTema(int idPublicacion) {
        try {
            Stage stage = (Stage) listaPublicacionesContainer.getScene().getWindow();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/DetallePublicacion.fxml"));
            Parent detalleRoot = loader.load();
            
            // Pasa el ID al controlador de detalle
            DetallePublicacionFXControlador detalleController = loader.getController();
            detalleController.cargarPublicacion(idPublicacion);
            
            stage.getScene().setRoot(detalleRoot); 
            stage.setTitle("EMPRESA MOMO - Discusión #" + idPublicacion);
            
        } catch (IOException e) {
            logger.error("Error al cargar la vista de Detalle de Publicación: {}", e.getMessage(), e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo cargar el detalle del tema.");
            alert.showAndWait();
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
            Stage stage = (Stage) tabForo.getScene().getWindow();
            
            // Carga el FXML de la vista del carrito
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Carrito.fxml"));
            Parent carritoRoot = loader.load();
            
            stage.getScene().setRoot(carritoRoot); 
            stage.setTitle("EMPRESA MOMO - Carrito de Compras");

        } catch (IOException e) {
            logger.error("Error al cargar la vista del Carrito: {}", e.getMessage(), e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo cargar la vista del Carrito.");
            alert.showAndWait();
        }
    }
    
    
     //botón "EMPRESA MOMO" para egresar al Catálogo en la barra superior.
     
    @FXML
    private void regresarAlCatalogo() {
        try {
            Stage stage = (Stage) tabForo.getScene().getWindow();
            
            // Carga el FXML del Catálogo
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Catalogo.fxml"));
            Parent catalogoRoot = loader.load();
            
            stage.getScene().setRoot(catalogoRoot); 
            stage.setTitle("EMPRESA MOMO - Catálogo Principal");

        } catch (IOException e) {
            logger.error("Error al cargar la vista del Catálogo: {}", e.getMessage(), e);
            Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo cargar la vista principal (Catálogo).");
            alert.showAndWait();
        }
    }
}