package com.momofigures.dao.impl;

import com.momofigures.dao.CarritoDAO;
import com.momofigures.modelo.ItemCarrito;
import com.momofigures.utiles.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CarritoDAOImpl implements CarritoDAO {

    private static final Logger logger = LoggerFactory.getLogger(CarritoDAOImpl.class);

    // Helper para cerrar recursos
    private void cerrarRecursos(Connection conn, PreparedStatement ps, ResultSet rs) {
        ConexionBD.cerrarRecursos(conn, ps, rs);
    }

    @Override
    public void agregarOActualizarItem(int idUsuario, int idProducto, int cantidad) {
        String SQL_UPDATE = "UPDATE Carrito SET cantidad = cantidad + ? WHERE id_usuario = ? AND id_producto = ?";
        String SQL_INSERT = "INSERT INTO Carrito (id_usuario, id_producto, cantidad) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement psUpdate = null;
        PreparedStatement psInsert = null;
        int filasAfectadas = 0;

        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);
            
            psUpdate = conn.prepareStatement(SQL_UPDATE);
            psUpdate.setInt(1, cantidad);
            psUpdate.setInt(2, idUsuario);
            psUpdate.setInt(3, idProducto);
            filasAfectadas = psUpdate.executeUpdate();

            if (filasAfectadas == 0) {
                psInsert = conn.prepareStatement(SQL_INSERT);
                psInsert.setInt(1, idUsuario);
                psInsert.setInt(2, idProducto);
                psInsert.setInt(3, cantidad);
                psInsert.executeUpdate();
            }
            
            conn.commit(); // Confirmar la transacción

        } catch (SQLException e) {
            logger.error("Error al agregar/actualizar ítem del carrito: {}", e.getMessage(), e);
            if (conn != null) {
                try {
                    conn.rollback(); // Deshacer en caso de error
                } catch (SQLException ex) {
                    logger.error("Error al realizar rollback: {}", ex.getMessage(), ex);
                }
            }
        } finally {
            cerrarRecursos(conn, psUpdate, null); 
            cerrarRecursos(null, psInsert, null);
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException ex) {
            }
        }
    }
    
    @Override
    public List<ItemCarrito> obtenerItems(int idUsuario) {
        List<ItemCarrito> items = new ArrayList<>();
        
        String SQL = "SELECT C.id_carrito, C.id_producto, C.cantidad, P.nombre, P.precio, P.imagenRuta " +
             "FROM Carrito C JOIN PRODUCTO P ON C.id_producto = P.id_producto " +
             "WHERE C.id_usuario = ?";
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, idUsuario);
            rs = ps.executeQuery();

            while (rs.next()) {
                ItemCarrito item = new ItemCarrito();
                item.setIdCarrito(rs.getInt("id_carrito"));
                item.setIdProducto(rs.getInt("id_producto"));
                item.setCantidad(rs.getInt("cantidad"));
                item.setNombreProducto(rs.getString("nombre"));
                item.setPrecioUnitario(rs.getBigDecimal("precio")); 
                item.setImagenRuta(rs.getString("imagenRuta"));
                
                items.add(item);
            }
        } catch (SQLException e) {
            logger.error("Error al obtener ítems del carrito: {}", e.getMessage(), e);
        } finally {
            cerrarRecursos(conn, ps, rs);
        }
        return items;
    }

    @Override
    public void actualizarCantidad(int idUsuario, int idProducto, int nuevaCantidad) {
        String SQL = "UPDATE Carrito SET cantidad = ? WHERE id_usuario = ? AND id_producto = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idProducto);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error al actualizar cantidad del carrito: {}", e.getMessage(), e);
        } finally {
            cerrarRecursos(conn, ps, null);
        }
    }

    @Override
    public void eliminarItem(int idUsuario, int idProducto) {
        String SQL = "DELETE FROM Carrito WHERE id_usuario = ? AND id_producto = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, idUsuario);
            ps.setInt(2, idProducto);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error al eliminar ítem del carrito: {}", e.getMessage(), e);
        } finally {
            cerrarRecursos(conn, ps, null);
        }
    }

    @Override
    public void limpiarCarrito(int idUsuario) {
        String SQL = "DELETE FROM Carrito WHERE id_usuario = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error al limpiar el carrito: {}", e.getMessage(), e);
        } finally {
            cerrarRecursos(conn, ps, null);
        }
    }
}
