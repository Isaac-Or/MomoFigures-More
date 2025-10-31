package com.momofigures.servicio;

import com.momofigures.dao.ProductoDAO;
import com.momofigures.dao.impl.ProductoDAOImpl;
import com.momofigures.modelo.Producto;
import java.util.List;

public class ProductoServicio {
    private final ProductoDAO productoDAO = new ProductoDAOImpl();

    // Lógica para el catálogo
    public List<Producto> obtenerCatalogoCompleto() {
        return productoDAO.obtenerTodos();
    }
    
    // Lógica para la búsqueda
    public List<Producto> buscarProductos(String criterioBusqueda) {
        if (criterioBusqueda == null || criterioBusqueda.trim().isEmpty()) {
            return productoDAO.obtenerTodos();
        }
        // Llama al DAO para la búsqueda
        return productoDAO.buscarPorNombre(criterioBusqueda);
    }
    
    public Producto obtenerProductoPorId(int id) {
        // Lógica de validación si el producto existe
        return productoDAO.obtenerPorId(id);
    }
}
