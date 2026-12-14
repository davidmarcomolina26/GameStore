/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.controlador;

/**
 *
 * @author david
 */

import gamestore.modelo.Cliente;
import gamestore.modelo.EstadoPedido;
import gamestore.modelo.LineaPedido;
import gamestore.modelo.Pedido;
import gamestore.modelo.Promocion;
import gamestore.servicio.ServicioPedidos;

import java.sql.SQLException;
import java.util.List;

/**
 * Gestiona las operaciones relacionadas con los pedidos de GameStore.
 */
public class ControladorPedidos {

    private final ServicioPedidos servicioPedidos;

    public ControladorPedidos() {
        this.servicioPedidos = new ServicioPedidos();
    }

    //Crea un pedido y actualiza el inventario.

    public Pedido crearPedido(
            Cliente cliente,
            List<LineaPedido> lineas,
            Promocion promocion) throws SQLException {

        return servicioPedidos.crearPedido(
                cliente,
                lineas,
                promocion
        );
    }

    //Cancela un pedido confirmado y devuelve los productos al inventario.

    public void cancelarPedido(Pedido pedido) throws SQLException {

        servicioPedidos.cancelarPedido(pedido);
    }

    //Cambia el estado de un pedido respetando las transiciones permitidas.

    public void cambiarEstado(
            Pedido pedido,
            EstadoPedido nuevoEstado) throws SQLException {

        servicioPedidos.cambiarEstado(
                pedido,
                nuevoEstado
        );
    }

    //Obtiene el historial de pedidos de un cliente.

    public List<Pedido> obtenerHistorialPedidos(
            Cliente cliente) throws SQLException {

        return servicioPedidos.obtenerHistorialPedidos(cliente);
    }
}