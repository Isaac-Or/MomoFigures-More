package com.momofigures.controlador;

import com.momofigures.dao.impl.UsuarioDAOImpl;
import com.momofigures.modelo.Usuario;
import com.momofigures.utiles.Hasher;

public class RegistroControlador {
    private final UsuarioDAOImpl usuarioDAO = new UsuarioDAOImpl();

    public int registrarNuevoUsuario(String nombre, String apellido, String telefono, String email, String password) {
        
        // Realiza validaciones como la longitud de password o el formato de email
        if (!email.contains("@") || password.length() < 6) {
            return -2; 
        }

        // Hashea la contraseña antes de guardar
        String passwordHash = Hasher.hashSimple(password);
        if (passwordHash == null) {
             System.err.println("Fallo al hashear la contraseña.");
             return -3; // Código para fallo de seguridad
        }

        // Crea objeto Usuario
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        nuevoUsuario.setTelefono(telefono);
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setPasswordHash(passwordHash); // Guarda el hash

        // Llama al DAO para registrar y obtener el ID
        return usuarioDAO.registrarUsuario(nuevoUsuario);
    }
}