package com.momofigures.dao.impl;

import com.momofigures.dao.ForoDAO;
import com.momofigures.modelo.Foro;
import com.momofigures.modelo.Respuesta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;


public class ForoDAOImplTest {

    private ForoDAO foroDAO;
        private int idPublicacionDePrueba; 

    @BeforeEach
    void setUp() {
        foroDAO = new ForoDAOImpl();
        
    }
    

    @Test
    void testCrearYObtenerPublicacion() {
        Foro publicacionNueva = new Foro();
        publicacionNueva.setTitulo("Test JUnit: Nueva Figura Exclusiva");
        publicacionNueva.setContenido("¿Alguien ha visto la nueva figura de edición limitada?");
        publicacionNueva.setIdUsuario(1); 
        publicacionNueva.setNombreUsuario("JUnitTester");

        int idGenerado = foroDAO.crearPublicacion(publicacionNueva);

        assertTrue(idGenerado > 0, "Debe generar un ID válido.");
        this.idPublicacionDePrueba = idGenerado;
        
        Foro publicacionObtenida = foroDAO.obtenerPublicacionPorId(idGenerado);
        
        assertNotNull(publicacionObtenida, "La publicación no debe ser nula.");
        assertEquals("Test JUnit: Nueva Figura Exclusiva", publicacionObtenida.getTitulo(), "El título debe coincidir.");
        assertEquals("Usuario Fijo", publicacionObtenida.getNombreUsuario(), "El nombre de usuario debe coincidir con el usuario 1 en la BD.");
        
        assertEquals(0, publicacionObtenida.getNumeroRespuestas(), "Al crearla, debe tener 0 respuestas.");
    }
    

    @Test
    void testBuscarPublicaciones() {

        List<Foro> resultados = foroDAO.buscarPublicaciones("Figura Exclusiva");

        assertNotNull(resultados, "La lista de resultados no debe ser nula.");

        assertTrue(resultados.size() >= 1, "Debe encontrar al menos un resultado con el término de búsqueda.");
    }

    
     // Prueba la creación y recuperación de respuestas (comentarios).
     
    @Test
    void testCrearYObtenerRespuestas() {
        Foro publicacionBase = new Foro();
        publicacionBase.setTitulo("Tema para Comentarios");
        publicacionBase.setContenido("Compruebo que los comentarios funcionan.");
        publicacionBase.setIdUsuario(1);
        int idTema = foroDAO.crearPublicacion(publicacionBase);
        assertTrue(idTema > 0, "Debe crearse la publicación base para las respuestas."); 

        Respuesta respuesta = new Respuesta();
        respuesta.setIdPublicacion(idTema);
        respuesta.setIdUsuario(2);
        respuesta.setContenido("¡Excelente tema! Dejaré mi comentario de prueba.");
        respuesta.setNombreUsuario("Comentarista");

        int idRespuesta = foroDAO.crearRespuesta(respuesta);

        assertTrue(idRespuesta > 0, "La respuesta debe generar un ID válido.");
        
        List<Respuesta> respuestas = foroDAO.obtenerRespuestasPorPublicacion(idTema);

        assertNotNull(respuestas, "La lista de respuestas no debe ser nula.");
        assertEquals(1, respuestas.size(), "Debe haber exactamente 1 respuesta para este tema.");
        

        Respuesta respuestaObtenida = respuestas.get(0);
        assertEquals("Pato", respuestaObtenida.getNombreUsuario(), "El nombre de usuario debe coincidir con el usuario 2 ('Pato') en la BD."); 
        assertEquals("¡Excelente tema! Dejaré mi comentario de prueba.", respuestaObtenida.getContenido(), "El contenido debe coincidir.");
        
        Foro publicacionActualizada = foroDAO.obtenerPublicacionPorId(idTema);
        assertEquals(1, publicacionActualizada.getNumeroRespuestas(), "El contador de respuestas del tema debe actualizarse a 1.");
    }
}