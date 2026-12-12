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
import java.util.List;

/**
 * Representa un pedido realizado en GameStore.
 */
public class Pedido {

    private Integer idPedido;
    private Cliente cliente;
    private Promocion promocion;
    private LocalDateTime fecha;
    private EstadoPedido estado;
    private List<LineaPedido> lineas;

    private long subtotalCentimos;
    private long descuentoCentimos;
    private long totalCentimos;

    
    //Constructor para crear un pedido nuevo.
    //Su estado inicial será CONFIRMADO.
 
    public Pedido(
            Cliente cliente,
            List<LineaPedido> lineas,
            Promocion promocion) {

        this.idPedido = null;
        setCliente(cliente);
        this.promocion = promocion;
        setFecha(LocalDateTime.now());
        setEstadoInicial(EstadoPedido.CONFIRMADO);
        setLineas(lineas);

        this.subtotalCentimos = calcularSubtotal();
        this.descuentoCentimos = calcularDescuento();
        this.totalCentimos = Math.subtractExact(
                subtotalCentimos, descuentoCentimos);
    }
    
    //Constructor para crear un pedido nuevo con un descuento calculado previamente.

    public Pedido(
            Cliente cliente,
            List<LineaPedido> lineas,
            Promocion promocion,
            long descuentoCentimos) {

        this.idPedido = null;
        setCliente(cliente);
        this.promocion = promocion;
        setFecha(LocalDateTime.now());
        setEstadoInicial(EstadoPedido.CONFIRMADO);
        setLineas(lineas);

        this.subtotalCentimos = calcularSubtotal();

        if (descuentoCentimos < 0
                || descuentoCentimos > subtotalCentimos) {
            throw new IllegalArgumentException(
                    "El descuento no puede superar el subtotal del pedido.");
        }

        if (promocion == null && descuentoCentimos != 0) {
            throw new IllegalArgumentException(
                    "No se puede aplicar un descuento sin promoción.");
        }

        this.descuentoCentimos = descuentoCentimos;

        this.totalCentimos = Math.subtractExact(
                subtotalCentimos, descuentoCentimos);
    }
    
    //Constructor para recuperar un pedido existente.
     
    public Pedido(
            Integer idPedido,
            Cliente cliente,
            Promocion promocion,
            LocalDateTime fecha,
            EstadoPedido estado,
            List<LineaPedido> lineas,
            long subtotalCentimos,
            long descuentoCentimos,
            long totalCentimos) {

        if (idPedido != null && idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        this.idPedido = idPedido;
        setCliente(cliente);
        this.promocion = promocion;
        setFecha(fecha);
        setEstadoInicial(estado);
        setLineas(lineas);

        if (subtotalCentimos < 0
                || descuentoCentimos < 0
                || totalCentimos < 0
                || descuentoCentimos > subtotalCentimos
                || totalCentimos != subtotalCentimos - descuentoCentimos) {

            throw new IllegalArgumentException(
                    "Los importes del pedido no son válidos.");
        }

        this.subtotalCentimos = subtotalCentimos;
        this.descuentoCentimos = descuentoCentimos;
        this.totalCentimos = totalCentimos;
    }

    public Integer getIdPedido() {
        return idPedido;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Promocion getPromocion() {
        return promocion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public long getSubtotalCentimos() {
        return subtotalCentimos;
    }

    public long getDescuentoCentimos() {
        return descuentoCentimos;
    }

    public long getTotalCentimos() {
        return totalCentimos;
    }

    public void asignarIdPedido(int idPedido) {
        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        if (this.idPedido != null) {
            throw new IllegalStateException(
                    "El pedido ya tiene un identificador.");
        }

        this.idPedido = idPedido;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        this.cliente = cliente;
    }

    public void setFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha no puede ser nula.");
        }

        this.fecha = fecha;
    }

    private void setEstadoInicial(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado no puede ser nulo.");
        }

        this.estado = estado;
    }

    private void setLineas(List<LineaPedido> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos una línea.");
        }

        if (lineas.stream().anyMatch(linea -> linea == null)) {
            throw new IllegalArgumentException(
                    "Las líneas del pedido no pueden ser nulas.");
        }

        this.lineas = List.copyOf(lineas);
    }

    /**
     * Calcula el subtotal sumando todas las líneas del pedido.
     */
    private long calcularSubtotal() {
        long subtotal = 0;

        for (LineaPedido linea : lineas) {
            subtotal = Math.addExact(
                    subtotal, linea.calcularSubtotalCentimos());
        }

        return subtotal;
    }

    /**
     * Calcula el descuento que se aplicará al pedido.
     */
    private long calcularDescuento() {
        if (promocion == null) {
            return 0;
        }

        return promocion.calcularDescuentoCentimos(subtotalCentimos);
    }

    /**
     * Cambia el estado del pedido respetando las transiciones permitidas.
     *
     * CONFIRMADO -> EN_PREPARACION o CANCELADO
     * EN_PREPARACION -> ENTREGADO
     */
    public void cambiarEstado(EstadoPedido nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado no puede ser nulo.");
        }

        boolean transicionPermitida = switch (estado) {
            case CONFIRMADO ->
                    nuevoEstado == EstadoPedido.EN_PREPARACION
                    || nuevoEstado == EstadoPedido.CANCELADO;

            case EN_PREPARACION ->
                    nuevoEstado == EstadoPedido.ENTREGADO;

            case ENTREGADO, CANCELADO -> false;
        };

        if (!transicionPermitida) {
            throw new IllegalStateException(
                    "No se puede cambiar el pedido de "
                    + estado + " a " + nuevoEstado + ".");
        }

        this.estado = nuevoEstado;
    }

    @Override
    public String toString() {
        return "Pedido #" + idPedido
                + " - " + cliente.getNombre()
                + " - " + estado
                + " - " + totalCentimos + " céntimos";
    }
}