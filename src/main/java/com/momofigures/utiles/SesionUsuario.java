package com.momofigures.utiles;

import com.momofigures.modelo.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SesionUsuario {
    
    private static final Logger logger = LoggerFactory.getLogger(SesionUsuario.class);
    
    // El patrón Singleton asegura que solo exista una instancia de la sesión
    private static SesionUsuario instancia;
    
    private Usuario usuarioActual; // Guarda el objeto Usuario completo si está logueado
    private boolean isLogueado = false;

    // Constructor privado para evitar instanciación externa
    private SesionUsuario() {}

    // Método de acceso estático
    public static SesionUsuario getInstancia() {
        if (instancia == null) {
            instancia = new SesionUsuario();
        }
        return instancia;
    }

    // Métodos de Sesión

    
     //Inicia la sesión con un objeto Usuario.
    
    public void iniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
        this.isLogueado = true;
        logger.info("Sesión iniciada para: {}", usuario.getEmail());
    }

    
     // Cierra la sesión.
    
    public void cerrarSesion() {
        this.usuarioActual = null;
        this.isLogueado = false;
        logger.info("Sesión cerrada.");
    }

    
    public int getIdUsuario() {
        return isLogueado && usuarioActual != null ? usuarioActual.getIdUsuario() : -1;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean isLogueado() {
        return isLogueado;
    }
}