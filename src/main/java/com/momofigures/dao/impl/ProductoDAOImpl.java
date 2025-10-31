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

public class ProductoDAOImpl implements ProductoDAO {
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
    
    // Implementación de obtenerTodos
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
            System.err.println("Error al obtener todos los productos: " + e.getMessage());
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return productos;
    }
    
    // Implementación de buscarPorNombre
    @Override
    public List<Producto> buscarPorNombre(String nombre) {
        List<Producto> productos = new ArrayList<>();
        // LIKE para buscar coincidencias parciales
        String SQL = "SELECT * FROM PRODUCTO WHERE nombre LIKE ? AND disponibilidad > 0";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            PreparedStatement ps = conn.prepareStatement(SQL);
            ps.setString(1, "%" + nombre + "%"); // % permite la búsqueda parcial
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar productos por nombre: " + e.getMessage());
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
