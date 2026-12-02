
package com.example.huellitasapp;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;

import java.io.Serializable;

public class Mascota implements Serializable {

    private String id;
    private String nombre;
    private String especie;
    private int edad;
    private boolean vacunado;
    private String estado;
    private String descripcion;

    // Constructor vacío requerido por Firestore
    public Mascota() {
    }

    // Constructor con los datos de la mascota
    public Mascota(String nombre, String especie, int edad,
                   boolean vacunado, String estado, String descripcion) {
        this.nombre = nombre;
        this.especie = especie;
        this.edad = edad;
        this.vacunado = vacunado;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    // ID del documento: no se guarda como campo
    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("nombre")
    public String getNombre() {
        return nombre;
    }

    @PropertyName("nombre")
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @PropertyName("especie")
    public String getEspecie() {
        return especie;
    }

    @PropertyName("especie")
    public void setEspecie(String especie) {
        this.especie = especie;
    }

    @PropertyName("edad")
    public int getEdad() {
        return edad;
    }

    @PropertyName("edad")
    public void setEdad(int edad) {
        this.edad = edad;
    }

    @PropertyName("vacunado")
    public boolean isVacunado() {
        return vacunado;
    }

    @PropertyName("vacunado")
    public void setVacunado(boolean vacunado) {
        this.vacunado = vacunado;
    }

    @PropertyName("estado")
    public String getEstado() {
        return estado;
    }

    @PropertyName("estado")
    public void setEstado(String estado) {
        this.estado = estado;
    }

    @PropertyName("descripcion")
    public String getDescripcion() {
        return descripcion;
    }

    @PropertyName("descripcion")
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
