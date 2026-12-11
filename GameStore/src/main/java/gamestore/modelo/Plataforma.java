/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */

/**
 * Representa una plataforma de videojuegos disponible en GameStore.
 */

public class Plataforma {

    private Integer idPlataforma;
    private String nombre;

    
    //Constructor para crear una plataforma nueva.
     
    public Plataforma(String nombre) {
        this(null, nombre);
    }

     //Constructor para recuperar una plataforma existente.
     
    public Plataforma(Integer idPlataforma, String nombre) {

        if (idPlataforma != null && idPlataforma <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        this.idPlataforma = idPlataforma;
        setNombre(nombre);
    }

    public Integer getIdPlataforma() {
        return idPlataforma;
    }

    public String getNombre() {
        return nombre;
    }

    public void asignarIdPlataforma(int idPlataforma) {

        if (idPlataforma <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        if (this.idPlataforma != null) {
            throw new IllegalStateException(
                    "La plataforma ya tiene un identificador."
            );
        }

        this.idPlataforma = idPlataforma;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la plataforma es obligatorio."
            );
        }

        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}