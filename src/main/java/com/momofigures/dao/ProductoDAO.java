package com.momofigures.dao;

import com.momofigures.modelo.Producto;
import java.util.List;

public interface ProductoDAO {
    // Mostrar el catálogo
    List<Producto> obtenerTodos(); 
    // Buscar por nombre y categoría
    List<Producto> buscarPorNombre(String nombre); 
    List<Producto> obtenerPorCategoria(int idCategoria); 
    Producto obtenerPorId(int id);
}
