package com.momofigures.utiles;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConexionBD {
    
    private static final Logger logger = LoggerFactory.getLogger(ConexionBD.class);
    
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=MomoFiguresDB;encrypt=false;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASS = "@G5223435";

    // Bloque estático para cargar el driver JDBC
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            logger.error("No se pudo cargar el driver de SQL Server.", e);
        }
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.error("Error al cerrar la conexión: {}", e.getMessage(), e);
            }
        }
    }

   public static void cerrarRecursos(Connection conn, PreparedStatement ps, ResultSet rs) {
        // Cierra ResultSet
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.error("Error al cerrar ResultSet: {}", e.getMessage(), e);
            }
        }
        
        // Cierra PreparedStatement
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                logger.error("Error al cerrar PreparedStatement: {}", e.getMessage(), e);
            }
        }
        cerrarConexion(conn);
    }
}