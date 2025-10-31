package com.momofigures.dao.impl;

import com.momofigures.dao.PedidoDAO;
import com.momofigures.modelo.ItemCarrito;
import com.momofigures.utiles.ConexionBD; 
import java.sql.*;
import java.util.List;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PedidoDAOImpl implements PedidoDAO {

    private static final Logger logger = LoggerFactory.getLogger(PedidoDAOImpl.class);

    @Override
    public int crearPedido(int idUsuario, BigDecimal total, List<ItemCarrito> items) {
        
        // SQL para la cabecera del Pedido
        String SQL_PEDIDO = "INSERT INTO PEDIDO (id_usuario, total, estado) VALUES (?, ?, 'Pendiente');";
        
        // SQL para el Detalle del Pedido
        String SQL_DETALLE = "INSERT INTO DETALLE_PEDIDO (id_pedido, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?);";
        
        // SQL para reducir el stock del producto
        String SQL_ACTUALIZAR_STOCK = "UPDATE PRODUCTO SET disponibilidad = disponibilidad - ? WHERE id_producto = ?;";
        
        // SQL para limpiar el Carrito al finalizar la compra
        String SQL_LIMPIAR_CARRITO = "DELETE FROM Carrito WHERE id_usuario = ?;";
        
        Connection conn = null;
        int idPedidoGenerado = -1;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            // Inserta cabecera del pedido
            PreparedStatement psPedido = conn.prepareStatement(SQL_PEDIDO, Statement.RETURN_GENERATED_KEYS);
            psPedido.setInt(1, idUsuario);
            psPedido.setBigDecimal(2, total);
            psPedido.executeUpdate();

            // Obtiene el ID del pedido recién creado
            ResultSet rs = psPedido.getGeneratedKeys();
            if (rs.next()) {
                idPedidoGenerado = rs.getInt(1);
            } else {
                throw new SQLException("Fallo al obtener el ID del pedido.");
            }

            // inserta detalles del pedido y reduce el stock
            PreparedStatement psDetalle = conn.prepareStatement(SQL_DETALLE);
            // Para actualizar el stock
            PreparedStatement psStock = conn.prepareStatement(SQL_ACTUALIZAR_STOCK);
            
            for (ItemCarrito item : items) {
                BigDecimal subtotal = item.getPrecioUnitario().multiply(new BigDecimal(item.getCantidad()));
                
                // Batch Detalle de Pedido
                psDetalle.setInt(1, idPedidoGenerado);
                psDetalle.setInt(2, item.getIdProducto());
                psDetalle.setInt(3, item.getCantidad());
                psDetalle.setBigDecimal(4, item.getPrecioUnitario());
                psDetalle.setBigDecimal(5, subtotal);
                psDetalle.addBatch(); 
                
                // Batch Actualización de Stock
                psStock.setInt(1, item.getCantidad());    // Cantidad a descontar
                psStock.setInt(2, item.getIdProducto());  // Producto a descontar
                psStock.addBatch();
            }
            
            psDetalle.executeBatch();
            psStock.executeBatch();

            // limpia el carrito
            PreparedStatement psLimpiar = conn.prepareStatement(SQL_LIMPIAR_CARRITO);
            psLimpiar.setInt(1, idUsuario);
            psLimpiar.executeUpdate();

            conn.commit();
            logger.info("Pedido {} creado y stock actualizado.", idPedidoGenerado);
            return idPedidoGenerado;

        } catch (SQLException e) {
            logger.error("Error en transacción de creación de pedido (ROLLBACK): {}", e.getMessage(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.warn("Transacción deshecha (Rollback).");
                } catch (SQLException ex) {
                    logger.error("Error al realizar rollback: {}", ex.getMessage(), ex);
                }
            }
            return -1; 
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }
}