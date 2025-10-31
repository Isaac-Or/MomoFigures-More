package com.momofigures.modelo;

import java.time.LocalDateTime;

public class Foro {
    private int idPublicacion;
    private int idUsuario;
    private int idProducto;
    private String titulo;
    private String contenido;
    private LocalDateTime fechaPublicacion;
    private String nombreUsuario;
    private int numeroRespuestas;

    // Constructor vacío
    public Foro() {}

    // Getters y Setters
    
    public int getIdPublicacion() { return idPublicacion; }
    public void setIdPublicacion(int idPublicacion) { this.idPublicacion = idPublicacion; }
    
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    
    public int getNumeroRespuestas() { return numeroRespuestas; }
    public void setNumeroRespuestas(int numeroRespuestas) { this.numeroRespuestas = numeroRespuestas; }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    
    
}