package com.momofigures.servicio;

import com.momofigures.dao.UsuarioDAO;
import com.momofigures.dao.impl.UsuarioDAOImpl;
import com.momofigures.modelo.Usuario;
import com.momofigures.utiles.SeguridadUtil;

public class UsuarioServicio {

    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl(); 

    public boolean registrarUsuario(Usuario usuario) {
        // Valida si el email ya existe
        if (usuarioDAO.buscarPorEmail(usuario.getEmail()) != null) {
            System.err.println("El email ya está registrado.");
            return false;
        }

        // Aplica seguridad. Hashea la contraseña
        String plainPassword = usuario.getPasswordHash();
        String hashedPassword = SeguridadUtil.hashPassword(plainPassword);
        usuario.setPasswordHash(hashedPassword);

        // Persiste el usuari
        int idGenerado = usuarioDAO.registrarUsuario(usuario);
        
        if (idGenerado > 0) {
            usuario.setIdUsuario(idGenerado);
            System.out.println("Usuario registrado exitosamente con ID: " + idGenerado);
            return true;
        }
        
        return false;
    }

    public Usuario autenticar(String email, String password) {
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        
        if (usuario != null) {
            // Esto verifica el hash de la contraseña
            if (SeguridadUtil.checkPassword(password, usuario.getPasswordHash())) {
                // Autenticación exitosa
                return usuario;
            }
        }
        // Autenticación fallida o usuario no encontrado
        return null; 
    }
}
