package com.momofigures.dao.impl;

import com.momofigures.modelo.Usuario;
import com.momofigures.dao.UsuarioDAO;
import com.momofigures.utiles.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UsuarioDAOImpl implements UsuarioDAO {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioDAOImpl.class);
    
    private static final String INSERT_SQL = 
            "INSERT INTO USUARIO (nombre, apellido, telefono, email, passwordHash) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_EMAIL_SQL = 
            "SELECT id_usuario, nombre, apellido, telefono, email, passwordHash, fecha_registro FROM USUARIO WHERE email = ?";
    
    // Sentencia SQL para autenticación
    private static final String AUTH_SQL = 
            "SELECT id_usuario, nombre, email FROM USUARIO WHERE email = ? AND passwordHash = ?";



    @Override
    public int registrarUsuario(Usuario usuario) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int generatedId = -1;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getTelefono());
            ps.setString(4, usuario.getEmail());
            ps.setString(5, usuario.getPasswordHash());
            
            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    generatedId = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error al registrar usuario: {}", e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return generatedId;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Usuario usuario = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SELECT_BY_EMAIL_SQL);
            ps.setString(1, email);
            
            rs = ps.executeQuery();

            if (rs.next()) {
                usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellido(rs.getString("apellido"));
                usuario.setTelefono(rs.getString("telefono"));
                usuario.setEmail(rs.getString("email"));
                usuario.setPasswordHash(rs.getString("passwordHash"));
            }
        } catch (SQLException e) {
            logger.error("Error al buscar usuario por email: {}", e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return usuario;
    }
    
    // Metodo de autenticación
    @Override
    public Usuario autenticar(String email, String passwordHash) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Usuario usuario = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(AUTH_SQL);
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            rs = ps.executeQuery();

            if (rs.next()) {
                usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setEmail(rs.getString("email"));
            }
        } catch (SQLException e) {
            logger.error("Error al intentar autenticar: {}", e.getMessage(), e);
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return usuario;
    }
}