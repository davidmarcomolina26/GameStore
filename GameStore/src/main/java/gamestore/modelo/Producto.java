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
 Clase abstracta que representa un producto de GameStore.
 Contiene los atributos y comportamientos comunes a todos los productos de la tienda.
 */

public abstract class Producto {

    private Integer idProducto;
    private String nombre;
    private String descripcion;
    private String marca;
    private long precioCentimos;
    private int stock;
    private boolean disponible;

    private final CategoriaProducto categoria;

    
    //Constructor para crear un producto nuevo.
    
    protected Producto(String nombre, String descripcion,
                       String marca, long precioCentimos,
                       int stock, CategoriaProducto categoria) {

        this(null, nombre, descripcion, marca,
                precioCentimos, stock, true, categoria);
    }

    
    //Constructor para recuperar un producto existente.
     
    protected Producto(Integer idProducto, String nombre,
                       String descripcion, String marca,
                       long precioCentimos, int stock,
                       boolean disponible, CategoriaProducto categoria) {

        if (idProducto != null && idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        this.idProducto = idProducto;
        setNombre(nombre);
        setDescripcion(descripcion);
        setMarca(marca);
        setPrecioCentimos(precioCentimos);
        setStock(stock);

        this.disponible = disponible;

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "La categoría no puede ser nula."
            );
        }

        this.categoria = categoria;
    }

    // GETTERS

    public Integer getIdProducto() {
        return idProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getMarca() {
        return marca;
    }

    public long getPrecioCentimos() {
        return precioCentimos;
    }

    public int getStock() {
        return stock;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public CategoriaProducto getCategoria() {
        return categoria;
    }

    // SETTERS

    public void asignarIdProducto(int idProducto) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo."
            );
        }

        if (this.idProducto != null) {
            throw new IllegalStateException(
                    "El producto ya tiene un identificador."
            );
        }

        this.idProducto = idProducto;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        this.nombre = nombre.trim();
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException(
                    "La marca es obligatoria."
            );
        }

        this.marca = marca.trim();
    }

    public void setPrecioCentimos(long precioCentimos) {
        if (precioCentimos < 0) {
            throw new IllegalArgumentException(
                    "El precio no puede ser negativo."
            );
        }

        this.precioCentimos = precioCentimos;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo."
            );
        }

        this.stock = stock;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    
    //Devuelve el precio expresado en euros.
     
    public double getPrecioEuros() {
        return precioCentimos / 100.0;
    }

    @Override
    public String toString() {
        return nombre + " - " + marca
                + " (" + getPrecioEuros() + " €)";
    }
}
