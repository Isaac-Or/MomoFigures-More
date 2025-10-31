package com.momofigures.dao.impl;

import com.momofigures.dao.ForoDAO;
import com.momofigures.modelo.Foro;
import com.momofigures.modelo.Respuesta;
import com.momofigures.utiles.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ForoDAOImpl implements ForoDAO {

    @Override
    public List<Foro> obtenerUltimasPublicaciones() {
        String SQL = "SELECT TOP 15 FP.id_publicacion, FP.titulo, FP.contenido, FP.fecha_publicacion, " +
                     "U.nombre, " +
                     "(SELECT COUNT(R.id_respuesta) FROM FORO_RESPUESTA R WHERE R.id_publicacion = FP.id_publicacion) AS num_respuestas " +
                     "FROM FORO_PUBLICACION FP JOIN USUARIO U ON FP.id_usuario = U.id_usuario " +
                     "ORDER BY FP.fecha_publicacion DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Foro> publicaciones = new ArrayList<>();

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            rs = ps.executeQuery();

            while (rs.next()) {
                Foro p = new Foro();
                p.setIdPublicacion(rs.getInt("id_publicacion"));
                p.setTitulo(rs.getString("titulo"));
                p.setContenido(rs.getString("contenido"));
                
                Timestamp ts = rs.getTimestamp("fecha_publicacion");
                p.setFechaPublicacion(ts.toLocalDateTime());
                
                p.setNombreUsuario(rs.getString("nombre"));
                p.setNumeroRespuestas(rs.getInt("num_respuestas"));
                
                publicaciones.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener publicaciones del foro: " + e.getMessage());
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return publicaciones;
    }
    
    @Override
    public int crearPublicacion(Foro publicacion) {
        String SQL = "INSERT INTO FORO_PUBLICACION (id_usuario, titulo, contenido, id_producto) " +
                     "VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int idGenerado = -1;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS);
            
            ps.setInt(1, publicacion.getIdUsuario()); 
            ps.setString(2, publicacion.getTitulo());
            ps.setString(3, publicacion.getContenido());
            
            if (publicacion.getIdProducto() > 0) {
                ps.setInt(4, publicacion.getIdProducto());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            
            int filasAfectadas = ps.executeUpdate();
            
            if (filasAfectadas > 0) {
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
                if (idGenerado > 0 && !conn.getAutoCommit()) {
                    conn.commit();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al crear la publicación en el foro: " + e.getMessage());
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return idGenerado;
    }
    
    @Override
    public Foro obtenerPublicacionPorId(int idPublicacion) {
        String SQL = "SELECT FP.*, U.nombre, " +
                     "(SELECT COUNT(R.id_respuesta) FROM FORO_RESPUESTA R WHERE R.id_publicacion = FP.id_publicacion) AS num_respuestas " +
                     "FROM FORO_PUBLICACION FP JOIN USUARIO U ON FP.id_usuario = U.id_usuario WHERE FP.id_publicacion = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Foro p = null;
        
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, idPublicacion);
            rs = ps.executeQuery();
            
            if (rs.next()) {
                p = new Foro();
                p.setIdPublicacion(rs.getInt("id_publicacion"));
                p.setIdUsuario(rs.getInt("id_usuario"));
                p.setTitulo(rs.getString("titulo"));
                p.setContenido(rs.getString("contenido"));
                p.setFechaPublicacion(rs.getTimestamp("fecha_publicacion").toLocalDateTime());
                p.setNombreUsuario(rs.getString("nombre"));
                p.setNumeroRespuestas(rs.getInt("num_respuestas")); 
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener detalle de la publicación: " + e.getMessage());
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return p;
    }
    
    @Override
    public List<Respuesta> obtenerRespuestasPorPublicacion(int idPublicacion) {
        String SQL = "SELECT R.*, U.nombre FROM FORO_RESPUESTA R JOIN USUARIO U ON R.id_usuario = U.id_usuario WHERE R.id_publicacion = ? ORDER BY R.fecha_respuesta ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Respuesta> respuestas = new ArrayList<>();

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(SQL);
            ps.setInt(1, idPublicacion);
            rs = ps.executeQuery();
            
            while (rs.next()) {
                Respuesta r = new Respuesta();
                r.setIdRespuesta(rs.getInt("id_respuesta"));
                r.setIdPublicacion(rs.getInt("id_publicacion"));
                r.setIdUsuario(rs.getInt("id_usuario"));
                r.setContenido(rs.getString("contenido"));
                r.setFechaRespuesta(rs.getTimestamp("fecha_respuesta").toLocalDateTime());
                r.setNombreUsuario(rs.getString("nombre")); 
                respuestas.add(r);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener respuestas del foro: " + e.getMessage());
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
        return respuestas;
    }
    
    @Override
    public int crearRespuesta(Respuesta respuesta) {
        String SQL_INSERT_RESPUESTA = "INSERT INTO FORO_RESPUESTA (id_publicacion, id_usuario, contenido) VALUES (?, ?, ?)";
        String SQL_UPDATE_CONTADOR = "UPDATE FORO_PUBLICACION SET numero_respuestas = numero_respuestas + 1 WHERE id_publicacion = ?";
        
        Connection conn = null;
        PreparedStatement psInsert = null;
        PreparedStatement psUpdate = null; 
        ResultSet rs = null;
        int idGenerado = -1;

        try {
            conn = ConexionBD.obtenerConexion();
            
            psInsert = conn.prepareStatement(SQL_INSERT_RESPUESTA, Statement.RETURN_GENERATED_KEYS);
            
            psInsert.setInt(1, respuesta.getIdPublicacion()); 
            psInsert.setInt(2, respuesta.getIdUsuario());
            psInsert.setString(3, respuesta.getContenido());
            
            int filasAfectadas = psInsert.executeUpdate();
            
            if (filasAfectadas > 0) {
                rs = psInsert.getGeneratedKeys();
                if (rs.next()) {
                    idGenerado = rs.getInt(1);
                }
                
                if (idGenerado > 0) {
                    psUpdate = conn.prepareStatement(SQL_UPDATE_CONTADOR);
                    psUpdate.setInt(1, respuesta.getIdPublicacion());
                    psUpdate.executeUpdate();
                    
                    if (!conn.getAutoCommit()) {
                        conn.commit();
                    }
                }
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) { System.err.println("Error al intentar rollback: " + ex.getMessage()); }
            }
            System.err.println("Error al crear la respuesta o actualizar contador en el foro: " + e.getMessage());
        } finally {
            if (psUpdate != null) {
                try { psUpdate.close(); } catch (SQLException ex) { /* Ignorar el error de cierre */ }
            }
            ConexionBD.cerrarRecursos(conn, psInsert, rs); 
        }
        return idGenerado;
    }
    
    @Override
    public List<Foro> buscarPublicaciones(String termino) {
    String terminoSQL = "%" + termino + "%";

    String SQL = "SELECT FP.id_publicacion, FP.titulo, FP.contenido, FP.fecha_publicacion, U.nombre, " +
                 "(SELECT COUNT(R.id_respuesta) FROM FORO_RESPUESTA R WHERE R.id_publicacion = FP.id_publicacion) AS num_respuestas " +
                 "FROM FORO_PUBLICACION FP JOIN USUARIO U ON FP.id_usuario = U.id_usuario " +
                 "WHERE FP.titulo LIKE ? OR FP.contenido LIKE ? " +
                 "ORDER BY FP.fecha_publicacion DESC";

    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    List<Foro> publicaciones = new ArrayList<>();

    try {
        conn = ConexionBD.obtenerConexion();
        ps = conn.prepareStatement(SQL);
        ps.setString(1, terminoSQL);
        ps.setString(2, terminoSQL); 
        
        rs = ps.executeQuery();
        while (rs.next()) {
            Foro p = new Foro();
            p.setIdPublicacion(rs.getInt("id_publicacion"));
            p.setTitulo(rs.getString("titulo"));
            p.setContenido(rs.getString("contenido"));
            
            Timestamp ts = rs.getTimestamp("fecha_publicacion");
            p.setFechaPublicacion(ts.toLocalDateTime());
            
            p.setNombreUsuario(rs.getString("nombre"));
            p.setNumeroRespuestas(rs.getInt("num_respuestas"));
            publicaciones.add(p);
        }
        
    } catch (SQLException e) {
        System.err.println("Error al buscar publicaciones del foro: " + e.getMessage());
    } finally {
        ConexionBD.cerrarRecursos(conn, ps, rs);
    }
    return publicaciones;
}
}
