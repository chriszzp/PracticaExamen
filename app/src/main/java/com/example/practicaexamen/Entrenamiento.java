package com.example.practicaexamen;

import java.io.Serializable;

public class Entrenamiento implements Serializable {
    private int icono;
    private String nombre;
    private String descripcion;
    private String duracion;

    public Entrenamiento(int icono, String nombre, String descripcion, String duracion) {
        this.icono = icono;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.duracion = duracion;
    }

    public int getIcono() {
        return icono;
    }

    public void setIcono(int icono) {
        this.icono = icono;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }
}

