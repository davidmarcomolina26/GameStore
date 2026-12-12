/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */

import java.time.LocalDateTime;

/**
 * Representa un aviso de disponibilidad solicitado por un cliente.
 */
public class AvisoDisponibilidad {

    public enum EstadoAviso {
        PENDIENTE,
        NOTIFICADO,
        CANCELADO
    }

    private Integer idAviso;
    private Cliente cliente;
    private Producto producto;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaNotificacion;
    private EstadoAviso estado;

    
    //Constructor para crear una solicitud nueva.
    
    public AvisoDisponibilidad(Cliente cliente, Producto producto) {
        this(null, cliente, producto, LocalDateTime.now(),
                null, EstadoAviso.PENDIENTE);
    }

    //Constructor para recuperar un aviso existente.
    
    public AvisoDisponibilidad(
            Integer idAviso,
            Cliente cliente,
            Producto producto,
            LocalDateTime fechaSolicitud,
            LocalDateTime fechaNotificacion,
            EstadoAviso estado) {

        if (idAviso != null && idAviso <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        if (cliente == null || producto == null
                || fechaSolicitud == null || estado == null) {
            throw new IllegalArgumentException(
                    "Los datos obligatorios del aviso no pueden ser nulos.");
        }

        if (estado == EstadoAviso.NOTIFICADO
                && fechaNotificacion == null) {
            throw new IllegalArgumentException(
                    "Un aviso notificado debe tener fecha de notificación.");
        }

        if (estado != EstadoAviso.NOTIFICADO
                && fechaNotificacion != null) {
            throw new IllegalArgumentException(
                    "Solo los avisos notificados pueden tener fecha de notificación.");
        }

        this.idAviso = idAviso;
        this.cliente = cliente;
        this.producto = producto;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaNotificacion = fechaNotificacion;
        this.estado = estado;
    }

    public Integer getIdAviso() {
        return idAviso;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Producto getProducto() {
        return producto;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public LocalDateTime getFechaNotificacion() {
        return fechaNotificacion;
    }

    public EstadoAviso getEstado() {
        return estado;
    }

    public void asignarIdAviso(int idAviso) {
        if (idAviso <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        if (this.idAviso != null) {
            throw new IllegalStateException(
                    "El aviso ya tiene un identificador.");
        }

        this.idAviso = idAviso;
    }

    
    //Marca el aviso como notificado.

    public void marcarNotificado() {
        if (estado != EstadoAviso.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se pueden notificar avisos pendientes.");
        }

        this.fechaNotificacion = LocalDateTime.now();
        this.estado = EstadoAviso.NOTIFICADO;
    }

     //Cancela una solicitud de disponibilidad pendiente.
     
    public void cancelar() {
        if (estado != EstadoAviso.PENDIENTE) {
            throw new IllegalStateException(
                    "Solo se pueden cancelar avisos pendientes.");
        }

        this.estado = EstadoAviso.CANCELADO;
    }

    @Override
    public String toString() {
        return "Aviso #" + idAviso
                + " - " + producto.getNombre()
                + " - " + estado;
    }
}