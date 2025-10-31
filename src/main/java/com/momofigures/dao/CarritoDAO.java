package com.momofigures.dao;

import com.momofigures.modelo.ItemCarrito;
import java.util.List;

public interface CarritoDAO {
    // Para agregar o actualizar la cantidad si el producto ya existe
    void agregarOActualizarItem(int idUsuario, int idProducto, int cantidad); 

    // Para obtener todos los ítems del carrito de un usuario
    List<ItemCarrito> obtenerItems(int idUsuario);

    // Para cambiar la cantidad de un ítem existente
    void actualizarCantidad(int idUsuario, int idProducto, int nuevaCantidad); 

    // Para eliminar un ítem del carrito
    void eliminarItem(int idUsuario, int idProducto);

    // Para limpiar el carrito después de la compra
    void limpiarCarrito(int idUsuario); 
}