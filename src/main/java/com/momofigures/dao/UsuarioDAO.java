package com.momofigures.dao;

import com.momofigures.modelo.Usuario;

public interface UsuarioDAO {
    Usuario autenticar(String email, String passwordHash);
    Usuario buscarPorEmail(String email);
    int registrarUsuario(Usuario usuario);

}