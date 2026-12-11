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
 * Representa una consola disponible en GameStore.
 */
public class Consola extends Producto {

    private Plataforma plataforma;
    private String modelo;
    private int almacenamientoGb;

    //Constructor para crear una consola nueva.
     
    public Consola(
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            Plataforma plataforma,
            String modelo,
            int almacenamientoGb) {

        super(
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                CategoriaProducto.CONSOLA
        );

        setPlataforma(plataforma);
        setModelo(modelo);
        setAlmacenamientoGb(almacenamientoGb);
    }

    
    //Constructor para recuperar una consola existente.
     
    public Consola(
            Integer idProducto,
            String nombre,
            String descripcion,
            String marca,
            long precioCentimos,
            int stock,
            boolean disponible,
            Plataforma plataforma,
            String modelo,
            int almacenamientoGb) {

        super(
                idProducto,
                nombre,
                descripcion,
                marca,
                precioCentimos,
                stock,
                disponible,
                CategoriaProducto.CONSOLA
        );

        setPlataforma(plataforma);
        setModelo(modelo);
        setAlmacenamientoGb(almacenamientoGb);
    }

    // GETTERS

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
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

    public void setModelo(String modelo) {

        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException(
                    "El modelo es obligatorio."
            );
        }

        this.modelo = modelo.trim();
    }

    public void setAlmacenamientoGb(int almacenamientoGb) {

        if (almacenamientoGb <= 0) {
            throw new IllegalArgumentException(
                    "El almacenamiento debe ser positivo."
            );
        }

        this.almacenamientoGb = almacenamientoGb;
    }

    @Override
    public String toString() {
        return super.toString()
                + " - " + modelo
                + " - " + almacenamientoGb + " GB"
                + " - " + plataforma.getNombre();
    }
}