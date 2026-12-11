/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */

import java.util.List;

/**
 * Representa un accesorio disponible en GameStore.
 */

public class Accesorio extends Producto {

    private String tipo;
    private List<Plataforma> plataformasCompatibles;

    //Constructor para crear un accesorio nuevo.
    
    public Accesorio(
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            String tipo,
            List<Plataforma> plataformasCompatibles) {

        super(
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                CategoriaProducto.ACCESORIO
        );

        setTipo(tipo);
        setPlataformasCompatibles(plataformasCompatibles);
    }

    //Constructor para recuperar un accesorio existente.
  
    public Accesorio(
            Integer idProducto,
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            boolean disponible,
            String tipo,
            List<Plataforma> plataformasCompatibles) {

        super(
                idProducto,
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                disponible,
                CategoriaProducto.ACCESORIO
        );

        setTipo(tipo);
        setPlataformasCompatibles(plataformasCompatibles);
    }

    // GETTERS

    public String getTipo() {
        return tipo;
    }

    public List<Plataforma> getPlataformasCompatibles() {
        return List.copyOf(plataformasCompatibles);
    }

    // SETTERS

    public void setTipo(String tipo) {

        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de accesorio es obligatorio."
            );
        }

        this.tipo = tipo.trim();
    }

    public void setPlataformasCompatibles(
            List<Plataforma> plataformasCompatibles) {

        if (plataformasCompatibles == null
                || plataformasCompatibles.isEmpty()) {

            throw new IllegalArgumentException(
                    "El accesorio debe tener al menos una "
                    + "plataforma compatible."
            );
        }

        if (plataformasCompatibles.stream().anyMatch(p -> p == null)) {
            throw new IllegalArgumentException(
                    "La lista no puede contener plataformas nulas."
            );
        }

        this.plataformasCompatibles =
                List.copyOf(plataformasCompatibles);
    }

    
    //Añade una nueva plataforma compatible.
    
    public void agregarPlataformaCompatible(Plataforma plataforma) {

        if (plataforma == null) {
            throw new IllegalArgumentException(
                    "La plataforma no puede ser nula."
            );
        }

        boolean existe = plataformasCompatibles.stream()
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(
                        plataforma.getNombre()
                ));

        if (existe) {
            throw new IllegalArgumentException(
                    "La plataforma ya está añadida."
            );
        }

        java.util.ArrayList<Plataforma> nuevas =
                new java.util.ArrayList<>(plataformasCompatibles);

        nuevas.add(plataforma);
        plataformasCompatibles = List.copyOf(nuevas);
    }

    @Override
    public String toString() {
        return super.toString()
                + " - " + tipo
                + " - Plataformas compatibles: "
                + plataformasCompatibles.stream()
                        .map(Plataforma::getNombre)
                        .toList();
    }
}
