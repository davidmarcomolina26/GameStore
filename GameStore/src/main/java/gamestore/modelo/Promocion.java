/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Representa una promoción o descuento de GameStore.
 */
public class Promocion {

    private Integer idPromocion;
    private String nombre;
    private String descripcion;
    private TipoDescuento tipoDescuento;
    private long valorDescuento;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private CategoriaProducto categoriaObjetivo;
    private Integer idProductoObjetivo;
    private boolean activa;

    //Constructor para crear una promoción nueva.
     
    public Promocion(
            String nombre,
            String descripcion,
            TipoDescuento tipoDescuento,
            long valorDescuento,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoriaObjetivo,
            Integer idProductoObjetivo) {

        this(null, nombre, descripcion, tipoDescuento, valorDescuento,
                fechaInicio, fechaFin, categoriaObjetivo,
                idProductoObjetivo, true);
    }

    //Constructor para recuperar una promoción existente.
    
    public Promocion(
            Integer idPromocion,
            String nombre,
            String descripcion,
            TipoDescuento tipoDescuento,
            long valorDescuento,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoriaObjetivo,
            Integer idProductoObjetivo,
            boolean activa) {

        if (idPromocion != null && idPromocion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        this.idPromocion = idPromocion;
        setNombre(nombre);
        setDescripcion(descripcion);
        setTipoDescuento(tipoDescuento);
        setValorDescuento(valorDescuento);
        setFechas(fechaInicio, fechaFin);
        setObjetivo(categoriaObjetivo, idProductoObjetivo);
        this.activa = activa;
    }

    public Integer getIdPromocion() {
        return idPromocion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public TipoDescuento getTipoDescuento() {
        return tipoDescuento;
    }

    public long getValorDescuento() {
        return valorDescuento;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public CategoriaProducto getCategoriaObjetivo() {
        return categoriaObjetivo;
    }

    public Integer getIdProductoObjetivo() {
        return idProductoObjetivo;
    }

    public boolean isActiva() {
        return activa;
    }

    public void asignarIdPromocion(int idPromocion) {
        if (idPromocion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }
        if (this.idPromocion != null) {
            throw new IllegalStateException(
                    "La promoción ya tiene un identificador.");
        }
        this.idPromocion = idPromocion;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null || descripcion.isBlank()
                ? null : descripcion.trim();
    }

    public void setTipoDescuento(TipoDescuento tipoDescuento) {
        if (tipoDescuento == null) {
            throw new IllegalArgumentException(
                    "El tipo de descuento no puede ser nulo.");
        }
        this.tipoDescuento = tipoDescuento;
    }

    //Para PORCENTAJE, el valor se expresa entre 1 y 100.
    //Para IMPORTE_FIJO, se expresa en céntimos.
     
    public void setValorDescuento(long valorDescuento) {
        if (valorDescuento <= 0) {
            throw new IllegalArgumentException(
                    "El descuento debe ser mayor que cero.");
        }

        if (tipoDescuento == TipoDescuento.PORCENTAJE
                && valorDescuento > 100) {
            throw new IllegalArgumentException(
                    "El porcentaje no puede superar el 100%.");
        }

        this.valorDescuento = valorDescuento;
    }

    public void setFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas no pueden ser nulas.");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la de inicio.");
        }

        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    //Una promoción puede dirigirse a una categoría o a un producto concreto.
     
    public void setObjetivo(
            CategoriaProducto categoriaObjetivo,
            Integer idProductoObjetivo) {

        if (idProductoObjetivo != null && idProductoObjetivo <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser positivo.");
        }

        if (categoriaObjetivo != null && idProductoObjetivo != null) {
            throw new IllegalArgumentException(
                    "La promoción solo puede tener un objetivo.");
        }

        this.categoriaObjetivo = categoriaObjetivo;
        this.idProductoObjetivo = idProductoObjetivo;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    //Comprueba si la promoción está activa y dentro de su periodo de validez.
    
    public boolean estaVigente(LocalDate fecha) {
        return activa
                && fecha != null
                && !fecha.isBefore(fechaInicio)
                && !fecha.isAfter(fechaFin);
    }

    //Calcula el descuento en céntimos sobre un importe.
     
    public long calcularDescuentoCentimos(long subtotalCentimos) {
        if (subtotalCentimos < 0) {
            throw new IllegalArgumentException(
                    "El subtotal no puede ser negativo.");
        }

        long descuento;

        if (tipoDescuento == TipoDescuento.PORCENTAJE) {
            descuento = BigDecimal.valueOf(subtotalCentimos)
                    .multiply(BigDecimal.valueOf(valorDescuento))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                    .longValueExact();
        } else {
            descuento = valorDescuento;
        }

        return Math.min(descuento, subtotalCentimos);
    }

    @Override
    public String toString() {
        return nombre + " - " + tipoDescuento + " (" + valorDescuento + ")";
    }
}
