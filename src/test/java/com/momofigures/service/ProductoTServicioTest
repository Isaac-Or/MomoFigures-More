package com.momofigures.service;

import com.momofigures.modelo.Producto;
import com.momofigures.servicio.ProductoServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ProductoTServicioTest {
    private ProductoServicio productoService;

    @BeforeEach
    void setUp() {
        productoService = new ProductoServicio();
        // Asegúrate que tu base de datos esté inicializada con al menos un producto.
    }

    @Test
    void testObtenerCatalogoNoVacio() {
        // ARRANGE: Preparación (hecha en setUp, el servicio está listo)
        
        // ACT
        List<Producto> catalogo = productoService.obtenerCatalogoCompleto();
        
        // ASSERT: El catálogo no debe estar vacío si hay productos de prueba
        assertNotNull(catalogo, "El catálogo no debe ser nulo.");
        assertFalse(catalogo.isEmpty(), "El catálogo debe contener al menos un producto de prueba.");
    }
    
    @Test
    void testBusquedaPorNombreExitosa() {
        // ARRANGE: Asumimos que la BD tiene un producto llamado 'Figura Goku Super Saiyan'
        String nombreBuscado = "Goku"; 
        
        // ACT (Req. 6)
        List<Producto> resultados = productoService.buscarProductos(nombreBuscado);
        
        // ASSERT: Debe encontrar al menos un producto que contenga "Goku"
        assertNotNull(resultados, "La lista de resultados no debe ser nula.");
        assertFalse(resultados.isEmpty(), "La búsqueda de 'Goku' debe retornar resultados.");
        assertTrue(resultados.get(0).getNombre().contains("Goku"), "El nombre del producto debe contener el criterio de búsqueda.");
    }

    @Test
    void testBusquedaVaciaRetornaCatalogoCompleto() {
        // ARRANGE:
        int tamañoCatalogo = productoService.obtenerCatalogoCompleto().size();
        
        // ACT: Búsqueda con criterio vacío o nulo
        List<Producto> resultadosNulo = productoService.buscarProductos(null);
        List<Producto> resultadosVacio = productoService.buscarProductos("   "); // Espacios en blanco
        
        // ASSERT
        assertEquals(tamañoCatalogo, resultadosNulo.size(), "Búsqueda nula debe retornar el catálogo completo.");
        assertEquals(tamañoCatalogo, resultadosVacio.size(), "Búsqueda con espacios debe retornar el catálogo completo.");
    }
}
