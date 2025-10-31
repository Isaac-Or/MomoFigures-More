package com.momofigures.controlador;

import com.momofigures.dao.impl.UsuarioDAOImpl;
import com.momofigures.modelo.Usuario;
import com.momofigures.utiles.SesionUsuario;

public class LoginControlador {
    private final UsuarioDAOImpl usuarioDAO = new UsuarioDAOImpl();

    public boolean intentarLogin(String email, String passwordHash) {
        Usuario usuario = usuarioDAO.autenticar(email, passwordHash);
        
        if (usuario != null) {
            // Iniciar la sesión si la autenticación es exitosa
            SesionUsuario.getInstancia().iniciarSesion(usuario);
            return true;
        } else {
            return false;
        }
    }
}