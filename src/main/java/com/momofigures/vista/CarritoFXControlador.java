package com.momofigures.vista;

import com.momofigures.controlador.CarritoControlador;
import com.momofigures.dao.PedidoDAO;
import com.momofigures.dao.impl.PedidoDAOImpl; 
import com.momofigures.modelo.ItemCarrito;
import com.momofigures.utiles.SesionUsuario;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CarritoFXControlador {

    private static final Logger logger = LoggerFactory.getLogger(CarritoFXControlador.class);

    //  Atributos FXML
    @FXML private GridPane gridCarritoItems;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTotal;
    @FXML private Label lblMensajeError;

    //  Instancias de Controladores y DAOs
    private final CarritoControlador carritoController = new CarritoControlador();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();

    // Métodos de Inicialización y Carga de Datos 

    @FXML
    public void initialize() {
        if (SesionUsuario.getInstancia().isLogueado()) {
            cargarItemsCarrito();
        } else {
            lblMensajeError.setText(" Debes iniciar sesión para ver el contenido de tu carrito.");
            lblMensajeError.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            lblTotal.setText("S/0.00");
            lblSubtotal.setText("S/0.00");
            logger.warn("Intento de acceder al carrito sin sesión iniciada.");
        }
    }

    private void cargarItemsCarrito() {
        int idUsuario = SesionUsuario.getInstancia().getIdUsuario();
        if (idUsuario == -1) return;
        
        // Limpia filas anteriores antes de cargar, pero mantiene los Constraints
        gridCarritoItems.getChildren().clear();
        
        gridCarritoItems.getColumnConstraints().clear();
        ColumnConstraints col0 = new ColumnConstraints(); col0.setPercentWidth(10); // Imagen
        ColumnConstraints col1 = new ColumnConstraints(); col1.setHgrow(Priority.ALWAYS); col1.setPercentWidth(35); // Producto/Nombre
        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(15); // Precio Unitario
        ColumnConstraints col3 = new ColumnConstraints(); col3.setPercentWidth(15); // Cantidad
        ColumnConstraints col4 = new ColumnConstraints(); col4.setPercentWidth(15); // Subtotal
        ColumnConstraints col5 = new ColumnConstraints(); col5.setPercentWidth(10); // Acciones (Eliminar)
        gridCarritoItems.getColumnConstraints().addAll(col0, col1, col2, col3, col4, col5);


        List<ItemCarrito> items = carritoController.obtenerItems(idUsuario);
        BigDecimal total = BigDecimal.ZERO;
        int rowIndex = 0;

        gridCarritoItems.add(crearEncabezado("Foto"), 0, rowIndex);
        gridCarritoItems.add(crearEncabezado("Producto"), 1, rowIndex);
        gridCarritoItems.add(crearEncabezado("Precio"), 2, rowIndex);
        gridCarritoItems.add(crearEncabezado("Cantidad"), 3, rowIndex);
        gridCarritoItems.add(crearEncabezado("Subtotal"), 4, rowIndex);
        gridCarritoItems.add(new Label(""), 5, rowIndex); // Espacio para el botón de acciones
        rowIndex++;

        if (items != null && !items.isEmpty()) {
            for (ItemCarrito item : items) {
                // Cálculo del subtotal del ítem
                BigDecimal itemSubtotal = item.getPrecioUnitario().multiply(new BigDecimal(item.getCantidad()));
                total = total.add(itemSubtotal);
                
                // Foto Miniatura columna 0
                gridCarritoItems.add(crearMiniatura(item.getImagenRuta()), 0, rowIndex);
                
                // Producto Columna 1
                Label lblNombre = new Label(item.getNombreProducto());
                lblNombre.setWrapText(true);
                gridCarritoItems.add(lblNombre, 1, rowIndex); 
                
                // Precio Unitario Columna 2
                gridCarritoItems.add(new Label("S/" + item.getPrecioUnitario().toString()), 2, rowIndex); 
                
                // Cantidad Columna 3
                TextField txtCantidad = new TextField(String.valueOf(item.getCantidad()));
                txtCantidad.setPrefWidth(50);
                gridCarritoItems.add(txtCantidad, 3, rowIndex); 
                
                // Subtotal Columna 4
                Label lblItemSubtotal = new Label("S/" + itemSubtotal.toString());
                lblItemSubtotal.setStyle("-fx-font-weight: bold;");
                gridCarritoItems.add(lblItemSubtotal, 4, rowIndex);
                
                // Eliminar Columna 5
                Button btnEliminar = new Button("X");
                btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                btnEliminar.setOnAction(e -> eliminarItem(item.getIdProducto()));
                gridCarritoItems.add(btnEliminar, 5, rowIndex);

                rowIndex++;
            }
        } else {
            logger.info("El carrito del usuario {} está vacío.", idUsuario);
            Label lblVacio = new Label("Tu carrito está vacío. ¡Añade productos!");
            lblVacio.setStyle("-fx-font-style: italic;");
            gridCarritoItems.add(lblVacio, 0, rowIndex, 6, 1);
        }
        
        lblSubtotal.setText("S/" + total.toString());
        lblTotal.setText("S/" + total.toString());
    }
    
    private ImageView crearMiniatura(String rutaImagen) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(50);
        imageView.setPreserveRatio(true);
        
        if (rutaImagen != null && !rutaImagen.isEmpty()) {
            String rutaCompleta = "/imagenes/" + rutaImagen; 
            try (InputStream inputStream = getClass().getResourceAsStream(rutaCompleta)) {
                if (inputStream != null) {
                    Image imagen = new Image(inputStream);
                    imageView.setImage(imagen);
                } else {
                    logger.error("Miniatura no encontrada en recursos: {}", rutaCompleta);
                }
            } catch (IOException e) {
                logger.error("Error al cargar imagen: {}", e.getMessage(), e);
            }
        }
        return imageView;
    }
    
    private Label crearEncabezado(String texto) {
        Label label = new Label(texto);
        label.setStyle("-fx-font-weight: bold; -fx-padding: 0 0 5 0;");
        return label;
    }

    private void eliminarItem(int idProducto) {
        int idUsuario = SesionUsuario.getInstancia().getIdUsuario();
        if (idUsuario == -1) return;
        
        carritoController.eliminarItem(idUsuario, idProducto);
        cargarItemsCarrito(); 
    }
    
    @FXML
    private void regresarAlCatalogo() {
        try {
            Stage stage = (Stage) lblTotal.getScene().getWindow(); 
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/Catalogo.fxml"));
            Parent catalogoRoot = loader.load();
            
            stage.getScene().setRoot(catalogoRoot); 
            stage.setTitle("EMPRESA MOMO - Catálogo Principal");
        } catch (IOException e) {
            logger.error("Error al cargar la vista del catálogo: {}", e.getMessage(), e);
        }
    }
    
    @FXML
    private void procederAlPago() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        
        if (!sesion.isLogueado()) {
            lblMensajeError.setText(" Acceso denegado: Debes iniciar sesión para proceder al pago.");
            logger.warn("Intento de proceder al pago sin sesión iniciada.");
            return;
        }

        int idUsuario = sesion.getIdUsuario(); 
        
        List<ItemCarrito> items = carritoController.obtenerItems(idUsuario); 
        if (items == null || items.isEmpty()) {
             lblMensajeError.setText("El carrito está vacío.");
             logger.warn("Intento de proceder al pago con el carrito vacío.");
             return;
        }
        
        try {
            BigDecimal total = new BigDecimal(lblTotal.getText().substring(2)); 

            int idPedido = pedidoDAO.crearPedido(idUsuario, total, items); 

            if (idPedido > 0) {
                logger.info("Pedido FINALIZADO con ID: {}", idPedido);
                lblMensajeError.setText("");
                mostrarConfirmacion(idPedido);
                
                cargarItemsCarrito(); // Vuelve a cargar para mostrar el carrito limpio o vacío
                
            } else {

                lblMensajeError.setText("Error al procesar el pedido. Fallo en la transacción de BD.");
            }
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
             logger.error("Error en el cálculo del total o formato de precio: {}", e.getMessage(), e);
             lblMensajeError.setText("Error en el cálculo del total o formato de precio.");
        }
    }
    
    private void mostrarConfirmacion(int idPedido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("¡Compra Exitosa!");
        alert.setHeaderText("¡Tu pedido ha sido procesado!");
        alert.setContentText("Tu número de pedido es: #" + idPedido + 
                             "\nAhora serás dirigido al catálogo.");
        alert.showAndWait();

    }
}