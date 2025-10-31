package com.momofigures.controlador;

import com.momofigures.modelo.Producto;
import com.momofigures.servicio.ProductoServicio;
import java.util.List;

public class CatalogoControlador {

    private final ProductoServicio productoService = new ProductoServicio();

    public List<Producto> obtenerCatalogo() {
        // Llama directamente al Service para obtener los datos
        return productoService.obtenerCatalogoCompleto();
    }

    public List<Producto> buscarProductos(String criterioBusqueda) {
        // Llama al Service para aplicar la lógica de búsqueda
        return productoService.buscarProductos(criterioBusqueda);
    }
    
}
