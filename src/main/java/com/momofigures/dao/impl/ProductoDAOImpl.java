package com.momofigures.dao.impl;

import com.momofigures.modelo.Producto;
import com.momofigures.dao.ProductoDAO;
import com.momofigures.utiles.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductoDAOImpl implements ProductoDAO {

    private static final Logger logger = LoggerFactory.getLogger(ProductoDAOImpl.class);
    
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setDisponibilidad(rs.getInt("disponibilidad"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setImagenRuta(rs.getString("ImagenRuta"));
        return p;
    }
    
    @Override
    public List<Producto> obtenerTodos() {
        List<Producto> productos = new ArrayList<>();
        String SQL = "SELECT * FROM PRODUCTO WHERE disponibilidad > 0";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            PreparedStatement ps = conn.prepareStatement(SQL);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            logger.error("Error al obtener todos los productos: {}", e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return productos;
    }
    
    @Override
    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> productos = new ArrayList<>();
        String SQL = "SELECT * FROM PRODUCTO WHERE nombre LIKE ? AND disponibilidad > 0";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            PreparedStatement ps = conn.prepareStatement(SQL);
            ps.setString(1, "%" + nombre + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            logger.error("Error al buscar productos por nombre: {}", e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return productos;
    }

    @Override
    public List<Producto> obtenerPorCategoria(int idCategoria) {
        return new ArrayList<>(); 
    }

    @Override
    public Producto obtenerPorId(int id) {
        return null; 
    }
}
