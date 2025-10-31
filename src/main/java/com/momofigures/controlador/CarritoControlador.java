package com.momofigures.controlador;

import com.momofigures.dao.CarritoDAO;
import com.momofigures.dao.impl.CarritoDAOImpl;
import com.momofigures.modelo.ItemCarrito;
import java.util.List;

public class CarritoControlador {
    
    private final CarritoDAO carritoDAO = new CarritoDAOImpl();

    public void agregarItem(int idUsuario, int idProducto, int cantidad) {
        carritoDAO.agregarOActualizarItem(idUsuario, idProducto, cantidad);
    }
    
    public List<ItemCarrito> obtenerItems(int idUsuario) {

        return carritoDAO.obtenerItems(idUsuario);
    }
    
    
     // Actualiza la cantidad de un producto específico en el carrito.
     
    public void actualizarCantidad(int idUsuario, int idProducto, int nuevaCantidad) {
        carritoDAO.actualizarCantidad(idUsuario, idProducto, nuevaCantidad);
    }
    
    
     // Elimina un producto del carrito del usuario.
     
    public void eliminarItem(int idUsuario, int idProducto) {
        carritoDAO.eliminarItem(idUsuario, idProducto);
    }
    
    
     //Limpia el carrito de un usuario.
     
    public void limpiarCarrito(int idUsuario) {
        carritoDAO.limpiarCarrito(idUsuario);
    }
}