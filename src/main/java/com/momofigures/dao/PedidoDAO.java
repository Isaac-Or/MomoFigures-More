package com.momofigures.dao;

import com.momofigures.modelo.ItemCarrito;
import java.util.List;
import java.math.BigDecimal;

public interface PedidoDAO {
    // Retorna el ID del pedido recién creado
    int crearPedido(int idUsuario, BigDecimal total, List<ItemCarrito> items);
    
}