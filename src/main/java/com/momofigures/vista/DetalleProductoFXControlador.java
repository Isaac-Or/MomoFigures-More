package com.momofigures.vista;

import com.momofigures.modelo.Producto;
import com.momofigures.controlador.CarritoControlador;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DetalleProductoFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(DetalleProductoFXControlador.class);

    // Componentes FXML del Detalle
    @FXML private ImageView imgProducto;
    @FXML private Label lblNombre;
    @FXML private Label lblDescripcionDetallada;
    @FXML private Label lblPrecio;
    @FXML private Label lblCostoEnvio;
    @FXML private Label lblStock;
    @FXML private TextField txtCantidad;
    @FXML private FlowPane relacionadosContainer;
    
    @FXML private Label lblEstadoCarrito;

    private final CarritoControlador carritoController = new CarritoControlador();
    private Producto productoActual; 
    public void setProducto(Producto producto) {
        this.productoActual = producto;
        cargarDetalleProducto();
        cargarProductosRelacionados(); 
    }
    
    private void cargarDetalleProducto() {
        if (productoActual == null) return;

        // Cargar Nombre y Descripción
        lblNombre.setText(productoActual.getNombre());
        lblDescripcionDetallada.setText(productoActual.getDescripcion()); 
        
        // Cargar Precio y Stock
        lblPrecio.setText("S/" + productoActual.getPrecio().toString());
        
        int stock = productoActual.getDisponibilidad();
        if (stock > 0) {
            lblStock.setText("En Stock. Cantidad: " + stock);
            lblStock.setStyle("-fx-text-fill: green;");
        } else {
            lblStock.setText("Agotado.");
            lblStock.setStyle("-fx-text-fill: red;");
        }
        
        // Cargar Imagen
        String imagenRuta = productoActual.getImagenRuta();
        if (imagenRuta != null && !imagenRuta.isEmpty()) {
            String rutaCompleta = "/imagenes/" + imagenRuta;
            InputStream inputStream = getClass().getResourceAsStream(rutaCompleta);
            if (inputStream != null) {
                try {
                    Image imagen = new Image(inputStream);
                    imgProducto.setImage(imagen);
                } catch (Exception e) {
                    logger.error("Error al cargar la imagen: {}", e.getMessage(), e);
                }
            } else {
                logger.error("Imagen no encontrada en recursos: {}", rutaCompleta);
            }
        }
    }

    private void cargarProductosRelacionados() {
        Label placeholder = new Label("Contenido de Productos Relacionados");
        relacionadosContainer.getChildren().add(placeholder);
    }

    @FXML
    private void regresarAlCatalogo() {
        try {
            Stage stage = (Stage) lblNombre.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Catalogo.fxml"));
            Parent catalogoRoot = loader.load();
            stage.getScene().setRoot(catalogoRoot);
            stage.setTitle("EMPRESA MOMO - Catálogo Principal");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del catálogo: {}", e.getMessage(), e);
        }
    }

    @FXML
    private void agregarAlCarrito() {

        SesionUsuario sesion = SesionUsuario.getInstancia();
        if (!sesion.isLogueado()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Acceso Denegado");
            alert.setHeaderText(null);
            alert.setContentText("Debes iniciar sesión para agregar productos al carrito.");
            alert.showAndWait();
            return;
        }
        
        if (productoActual == null) return;
        
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText());
            int idProducto = productoActual.getIdProducto();
            int idUsuario = sesion.getIdUsuario(); //  Obtener ID del usuario logueado

            if (cantidad > 0) {
                carritoController.agregarItem(idUsuario, idProducto, cantidad);
                
                // Mostrar feedback de éxito
                lblEstadoCarrito.setText(" ¡" + cantidad + "x " + productoActual.getNombre() + " añadido al carrito!");
                lblEstadoCarrito.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                logger.info("Producto añadido al carrito. Usuario: {}, Producto ID: {}, Cantidad: {}", idUsuario, idProducto, cantidad);

            } else {
                // Mostrar error si la cantidad es 0 o negativa
                lblEstadoCarrito.setText(" La cantidad debe ser mayor a cero.");
                lblEstadoCarrito.setStyle("-fx-text-fill: orange;");
                logger.warn("Intento de agregar cantidad no válida (<= 0) al carrito. Producto ID: {}", idProducto);
            }
        } catch (NumberFormatException e) {
            lblEstadoCarrito.setText(" Error: Cantidad no válida.");
            lblEstadoCarrito.setStyle("-fx-text-fill: red;");
            logger.error("Error de formato al ingresar cantidad en el carrito: {}", txtCantidad.getText());
        }
    }

    @FXML
    private void verEnForos() {
        // Lógica para abrir un enlace o pestaña de foros
        logger.info("Abriendo foros para producto: {}", productoActual.getNombre());
    }
    
    @FXML
    private void irAlCarrito() {
        // Verifica la Sesión antes de navegar
        if (!SesionUsuario.getInstancia().isLogueado()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Debes iniciar sesión para ver el carrito.");
            alert.showAndWait();
            return;
        }
        
        try {
            Stage stage = (Stage) lblNombre.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Carrito.fxml"));
            Parent carritoRoot = loader.load();
            
            stage.getScene().setRoot(carritoRoot); 
            stage.setTitle("EMPRESA MOMO - Carrito de Compras");

        } catch (IOException e) {
            logger.error("Error al cargar la vista del carrito desde DetalleProducto: {}", e.getMessage(), e);
        }
    }
}