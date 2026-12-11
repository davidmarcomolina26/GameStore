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
 * Representa un videojuego disponible en GameStore.
 */
public class Videojuego extends Producto {

    private Plataforma plataforma;
    private String genero;
    private int clasificacionEdad;
 
    //Constructor para crear un videojuego nuevo.
   
    public Videojuego(
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            Plataforma plataforma,
            String genero,
            int clasificacionEdad) {

        super(
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                CategoriaProducto.VIDEOJUEGO
        );

        setPlataforma(plataforma);
        setGenero(genero);
        setClasificacionEdad(clasificacionEdad);
    }

    //Constructor para recuperar un videojuego existente.
   
    public Videojuego(
            Integer idProducto,
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            boolean disponible,
            Plataforma plataforma,
            String genero,
            int clasificacionEdad) {

        super(
                idProducto,
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                disponible,
                CategoriaProducto.VIDEOJUEGO
        );

        setPlataforma(plataforma);
        setGenero(genero);
        setClasificacionEdad(clasificacionEdad);
    }

    // GETTERS

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public String getGenero() {
        return genero;
    }

    public int getClasificacionEdad() {
        return clasificacionEdad;
    }

    // SETTERS

    public void setPlataforma(Plataforma plataforma) {

        if (plataforma == null) {
            throw new IllegalArgumentException(
                    "La plataforma es obligatoria."
            );
        }

        this.plataforma = plataforma;
    }

    public void setGenero(String genero) {

        if (genero == null || genero.isBlank()) {
            throw new IllegalArgumentException(
                    "El género es obligatorio."
            );
        }

        this.genero = genero.trim();
    }

    public void setClasificacionEdad(int clasificacionEdad) {

        if (clasificacionEdad != 3
                && clasificacionEdad != 7
                && clasificacionEdad != 12
                && clasificacionEdad != 16
                && clasificacionEdad != 18) {

            throw new IllegalArgumentException(
                    "Clasificación PEGI no válida."
            );
        }

        this.clasificacionEdad = clasificacionEdad;
    }

    @Override
    public String toString() {
        return super.toString()
                + " - " + plataforma.getNombre()
                + " - " + genero;
    }
}