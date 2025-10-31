package com.momofigures.controlador;

import com.momofigures.modelo.Usuario;
import com.momofigures.servicio.UsuarioServicio;

public class UsuarioControlador {
    private final UsuarioServicio usuarioService = new UsuarioServicio();

    public String handleRegistro(String nombre, String apellido, String telefono, String email, String password) {
        if (password == null || password.length() < 6) {
            return "Error: La contraseña debe tener al menos 6 caracteres.";
        }
        
        // El controlador crea el objeto modelo
        Usuario nuevoUsuario = new Usuario(nombre, apellido, telefono, email, password);
        
        // Llama a la capa de servicio
        if (usuarioService.registrarUsuario(nuevoUsuario)) {
            return "Registro exitoso. ¡Bienvenido, " + nuevoUsuario.getNombre() + "!";
        } else {
            return "Error: El email ya está en uso o ocurrió un problema de conexión.";
        }
    }

    public String handleLogin(String email, String password) {
        Usuario usuarioLogueado = usuarioService.autenticar(email, password);
        
        if (usuarioLogueado != null) {
            return "Login exitoso. Hola, " + usuarioLogueado.getNombre();
        } else {
            return "Error: Credenciales inválidas.";
        }
    }
}
