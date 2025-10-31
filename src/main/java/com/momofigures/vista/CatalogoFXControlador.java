package com.momofigures.vista;

import com.momofigures.controlador.CatalogoControlador;
import com.momofigures.modelo.Producto;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage; 
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CatalogoFXControlador {
    
    private static final Logger logger = LoggerFactory.getLogger(CatalogoFXControlador.class);
    
    // Componentes de la UI
    @FXML private TextField txtBusqueda;
    @FXML private FlowPane catalogoContainer; 
    @FXML private FlowPane preventasContainer; 
    @FXML private Button btnPerfilLogin;

    private final CatalogoControlador catalogoController = new CatalogoControlador();

    @FXML
    public void initialize() {
        logger.info("Cargando catálogo...");
        
        cargarProductos(catalogoController.obtenerCatalogo(), catalogoContainer);
        cargarProductos(catalogoController.obtenerCatalogo(), preventasContainer); 
        actualizarEstadoBotonLogin();
    }

    @FXML
    public void buscarProductosAction() {
        String criterio = txtBusqueda.getText();
        List<Producto> resultados = catalogoController.buscarProductos(criterio);
        cargarProductos(resultados, catalogoContainer); 
    }

        @FXML
        private void handlePerfilLogin() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        
        if (sesion.isLogueado()) {
            // Opción 1: Abrir vista de Perfil
            // Opción 2: Mostrar un diálogo para Cerrar Sesión
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Deseas cerrar la sesión de " + sesion.getUsuarioActual().getNombre() + "?");
            alert.setTitle("Cerrar Sesión");
            alert.setHeaderText(null);
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    sesion.cerrarSesion();
                    actualizarEstadoBotonLogin();
                }
            });
        } else {
            // Redirigir a la vista de Login
            navegarALogin();
        }
    }

    private void cargarProductos(List<Producto> productos, FlowPane contenedor) {
        contenedor.getChildren().clear();

        if (productos.isEmpty()) {
            contenedor.getChildren().add(new Label("No se encontraron productos disponibles."));
            return;
        }

        for (Producto p : productos) {
            VBox tarjeta = crearTarjetaProducto(p); 
            contenedor.getChildren().add(tarjeta);
        }
    }
    
    // Helper para crear visualmente una tarjeta
    private VBox crearTarjetaProducto(Producto producto) {
        
        VBox card = new VBox(5); 
        final double CARD_WIDTH = 220;
        final double CARD_HEIGHT = 420; 
        
        card.setAlignment(Pos.CENTER); 
        card.setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        card.setMaxSize(CARD_WIDTH, CARD_HEIGHT); 
        card.setStyle("-fx-border-color: lightgray; -fx-padding: 10px; -fx-cursor: hand;"); // cursor:hand para indicar que es clickeable
        
        card.setOnMouseClicked(event -> {
            abrirDetalleProducto(producto); 
        });
        
        // Relleno de la tarjeta con datos del objeto Producto
        String imagenRuta = producto.getImagenRuta();
        String nombre = producto.getNombre();
        BigDecimal precio = producto.getPrecio();
        String descripcion = producto.getDescripcion();
        
        // Bloque de carga de imagen
        if (imagenRuta != null && !imagenRuta.isEmpty()) {
            String rutaCompleta = "/imagenes/" + imagenRuta;
            
            try (InputStream inputStream = getClass().getResourceAsStream(rutaCompleta)) {
                if (inputStream != null) {
                    ImageView imageView = new ImageView();
                    Image imagen = new Image(inputStream);
                    imageView.setImage(imagen);
                    imageView.setFitWidth(CARD_WIDTH - 20); 
                    imageView.setFitHeight(250); 
                    imageView.setPreserveRatio(true); 
                    
                    VBox imageWrapper = new VBox(imageView);
                    imageWrapper.setAlignment(Pos.CENTER);
                    card.getChildren().add(imageWrapper);
                } else {
                    logger.error("Ruta no encontrada: {}", rutaCompleta);
                    card.getChildren().add(crearPlaceholder("[IMG - RUTA NO ENCONTRADA]"));
                }
            } catch (Exception e) {
                logger.error("Error al cargar la imagen {} - {}", imagenRuta, e.getMessage(), e);
                card.getChildren().add(crearPlaceholder("[IMG - ERROR]"));
            }
        } else {
            card.getChildren().add(crearPlaceholder("[SIN IMAGEN]"));
        }
        
        // Etiqueta del Nombre 
        Label lblNombre = new Label(nombre);
        lblNombre.setStyle("-fx-font-weight: bold;");
        lblNombre.setWrapText(true);
        
        // Etiqueta de la Descripción 
        Label lblDescripcion = new Label(descripcion);
        lblDescripcion.setWrapText(true);
        lblDescripcion.setMaxWidth(CARD_WIDTH - 20); 
        lblDescripcion.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");
        
        // Etiqueta del Precio
        Label lblPrecio = new Label("S/" + precio.toString());
        lblPrecio.setStyle("-fx-text-fill: green; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        card.getChildren().addAll(lblNombre, lblDescripcion, lblPrecio);
        return card;
    }
    
    // Método auxiliar para crear placeholders
    private Label crearPlaceholder(String texto) {
        Label lblPlaceholder = new Label(texto);
        lblPlaceholder.setMinSize(200, 250); 
        lblPlaceholder.setStyle("-fx-background-color: #ecf0f1; -fx-alignment: center;");
        return lblPlaceholder;
    }


    private void abrirDetalleProducto(Producto producto) {
        try {
            Stage stage = (Stage) catalogoContainer.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/DetalleProducto.fxml"));
            Parent root = loader.load();
            // Obtiene el controlador de la nueva ventana
            DetalleProductoFXControlador detalleController = loader.getController();
            
            // Pasa el objeto Producto
            detalleController.setProducto(producto); 
            
            // Configura y muestra la nueva ventana
            Scene scene = stage.getScene();
            scene.setRoot(root);
            stage.setScene(scene);
            stage.setTitle("Detalle de Producto: " + producto.getNombre());
            stage.show();
            
        } catch (IOException e) {
            logger.error("Error al cargar la ventana de detalle (/vista/DetalleProducto.fxml): {}", e.getMessage(), e);
        }
    }
    @FXML
private void irAlCarrito() {
    try {
        Stage stage = (Stage) txtBusqueda.getScene().getWindow();
        
        // Cargar el FXML de la vista de carrito
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Carrito.fxml"));
        Parent carritoRoot = loader.load();
        
        stage.getScene().setRoot(carritoRoot); 
        
        stage.setTitle("EMPRESA MOMO - Carrito de Compras");

        } catch (IOException e) {
            logger.error("Error al cargar la vista del carrito: {}", e.getMessage(), e);
        }
        }
        private void actualizarEstadoBotonLogin() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        if (sesion.isLogueado()) {
            btnPerfilLogin.setText("Hola, " + sesion.getUsuarioActual().getNombre());
        } else {
            btnPerfilLogin.setText("Iniciar Sesión");
        }
    }
        private void navegarALogin() {
        try {
            Stage stage = (Stage) btnPerfilLogin.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Login.fxml"));
            Parent loginRoot = loader.load();
            stage.getScene().setRoot(loginRoot); 
            stage.setTitle("EMPRESA MOMO - Iniciar Sesión");
        } catch (IOException e) {
            logger.error("Error al cargar la vista de Login: {}", e.getMessage(), e);
        }
    }
    @FXML
private void irAlForo() {
    try {
        // Se obtiene la Stage actual a partir de cualquier elemento de la escena
        Stage stage = (Stage) btnPerfilLogin.getScene().getWindow();
        
        // Carga el FXML de la vista del foro
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Foro.fxml"));
        Parent foroRoot = loader.load();
        
        // Reemplaza la vista en el Stage actual
        stage.getScene().setRoot(foroRoot); 
        stage.setTitle("EMPRESA MOMO - Foro de la Comunidad");

    } catch (IOException e) {
        logger.error("Error al cargar la vista del Foro (/vista/Foro.fxml): {}", e.getMessage(), e);
        Alert alert = new Alert(Alert.AlertType.ERROR, "No se pudo cargar la vista del Foro.");
        alert.showAndWait();
    }
}
}