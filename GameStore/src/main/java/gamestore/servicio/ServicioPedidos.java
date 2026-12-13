/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import gamestore.modelo.Cliente;
import gamestore.modelo.EstadoPedido;
import gamestore.modelo.LineaPedido;
import gamestore.modelo.Pedido;
import gamestore.modelo.Producto;
import gamestore.modelo.Promocion;
import gamestore.persistencia.PedidoDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


/**
 * Gestiona la lógica de negocio relacionada con los pedidos.
 */
public class ServicioPedidos {

    private final PedidoDAO pedidoDAO;
    private final ServicioPromociones servicioPromociones;

    public ServicioPedidos() {
        this.pedidoDAO = new PedidoDAO();
        this.servicioPromociones = new ServicioPromociones();
    }

    //Crea un pedido y actualiza el inventario.
    //Si se utiliza una promoción, comprueba que sea válida y aplicable.

    public Pedido crearPedido(
            Cliente cliente,
            List<LineaPedido> lineas,
            Promocion promocion) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        if (cliente.getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe estar registrado.");
        }

        if (!cliente.isActivo()) {
            throw new IllegalArgumentException(
                    "El cliente no tiene una cuenta activa.");
        }

        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto.");
        }

        //Comprobar que todos los productos son válidos y no están duplicados.

        Set<Integer> productosIncluidos = new HashSet<>();

        for (LineaPedido linea : lineas) {

            if (linea == null || linea.getProducto() == null) {
                throw new IllegalArgumentException(
                        "Las líneas del pedido no pueden ser nulas.");
            }

            Producto producto = linea.getProducto();

            if (producto.getIdProducto() == null) {
                throw new IllegalArgumentException(
                        "Todos los productos deben estar registrados.");
            }

            if (!productosIncluidos.add(producto.getIdProducto())) {
                throw new IllegalArgumentException(
                        "Un producto no puede aparecer en varias líneas del pedido.");
            }
        }

        //Calcular el descuento de la promoción, si existe.

        long descuentoCentimos = 0;
        LocalDate fechaCompra = LocalDate.now();

        if (promocion != null) {

            if (promocion.getIdPromocion() == null) {
                throw new IllegalArgumentException(
                        "La promoción debe estar registrada.");
            }

            if (!promocion.estaVigente(fechaCompra)) {
                throw new IllegalArgumentException(
                        "La promoción no está vigente.");
            }

            boolean aplicable = lineas.stream()
                    .anyMatch(linea ->
                            servicioPromociones.esAplicable(
                                    promocion,
                                    linea.getProducto()));

            if (!aplicable) {
                throw new IllegalArgumentException(
                        "La promoción no se puede aplicar a los productos del pedido.");
            }

            descuentoCentimos =
                    servicioPromociones.calcularDescuentoCentimos(
                            promocion,
                            lineas,
                            fechaCompra);
        }

        //Crear el pedido con el descuento calculado.

        Pedido pedido = new Pedido(
                cliente,
                lineas,
                promocion,
                descuentoCentimos
        );

        //Registrar el pedido y actualizar el stock.

        pedidoDAO.insertar(pedido);

        return pedido;
    }

    //Cancela un pedido confirmado y devuelve los productos al inventario.

    public void cancelarPedido(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getIdPedido() == null) {
            throw new IllegalArgumentException(
                    "El pedido debe estar registrado.");
        }

        if (pedido.getEstado() != EstadoPedido.CONFIRMADO) {
            throw new IllegalStateException(
                    "Solo se pueden cancelar pedidos confirmados.");
        }

        //Actualizar la base de datos y devolver el stock.

        pedidoDAO.cancelar(pedido.getIdPedido());

        //Actualizar el objeto Java después de confirmar la operación.

        pedido.cambiarEstado(EstadoPedido.CANCELADO);
    }

    //Cambia el estado de un pedido respetando las transiciones permitidas.

    public void cambiarEstado(
            Pedido pedido,
            EstadoPedido nuevoEstado) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getIdPedido() == null) {
            throw new IllegalArgumentException(
                    "El pedido debe estar registrado.");
        }

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado no puede ser nulo.");
        }

        if (nuevoEstado == EstadoPedido.CANCELADO) {
            throw new IllegalArgumentException(
                    "Para cancelar un pedido debe utilizarse cancelarPedido().");
        }

        //Comprobar que el cambio de estado está permitido.

        boolean permitido
                = (pedido.getEstado() == EstadoPedido.CONFIRMADO
                && nuevoEstado == EstadoPedido.EN_PREPARACION)
                || (pedido.getEstado() == EstadoPedido.EN_PREPARACION
                && nuevoEstado == EstadoPedido.ENTREGADO);

        if (!permitido) {
            throw new IllegalStateException(
                    "No se puede cambiar el pedido de "
                    + pedido.getEstado() + " a " + nuevoEstado + ".");
        }

        //Actualizar la base de datos.

        pedidoDAO.cambiarEstado(
                pedido.getIdPedido(),
                nuevoEstado);

        //Actualizar el objeto Java.

        pedido.cambiarEstado(nuevoEstado);
    }
    
    //Obtiene el historial de pedidos de un cliente.
    //Solamente permite consultar el historial de clientes registrados y activos.

    public List<Pedido> obtenerHistorialPedidos(
            Cliente cliente) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        if (cliente.getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe estar registrado.");
        }

        if (!cliente.isActivo()) {
            throw new IllegalStateException(
                    "La cuenta del cliente está desactivada.");
        }

        //Recuperar los pedidos del cliente desde la base de datos.

        return pedidoDAO.obtenerPorCliente(cliente.getIdUsuario());
    }
}