// Interfaz: ForoDAO.java
package com.momofigures.dao;

import com.momofigures.modelo.Foro;
import com.momofigures.modelo.Respuesta;
import java.util.List;

public interface ForoDAO {
    List<Foro> obtenerUltimasPublicaciones();
    List<Foro> buscarPublicaciones(String termino);
    Foro obtenerPublicacionPorId(int idPublicacion);
    List<Respuesta> obtenerRespuestasPorPublicacion(int idPublicacion);
    
    int crearPublicacion(Foro publicacion);
    int crearRespuesta(Respuesta respuesta);
}