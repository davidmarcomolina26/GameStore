/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import gamestore.modelo.AvisoDisponibilidad;
import gamestore.modelo.Cliente;
import gamestore.modelo.Producto;
import gamestore.persistencia.AvisoDisponibilidadDAO;

import java.sql.SQLException;

/**
 * Gestiona la lógica de negocio relacionada con los avisos
 * de disponibilidad.
 */
public class ServicioAvisosDisponibilidad {

    private final AvisoDisponibilidadDAO avisoDAO;

    public ServicioAvisosDisponibilidad() {
        this.avisoDAO = new AvisoDisponibilidadDAO();
    }

    //Registra una solicitud de aviso de disponibilidad.

    public AvisoDisponibilidad solicitarAviso(
            Cliente cliente,
            Producto producto) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo.");
        }

        if (cliente.getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe estar registrado.");
        }

        if (!cliente.isActivo()) {
            throw new IllegalArgumentException(
                    "El cliente no tiene una cuenta activa.");
        }

        if (producto.getIdProducto() == null) {
            throw new IllegalArgumentException(
                    "El producto debe estar registrado.");
        }

        if (producto.getStock() > 0) {
            throw new IllegalStateException(
                    "El producto todavía tiene unidades disponibles.");
        }

        //Comprobar si ya existe un aviso pendiente para este producto.

        boolean existeAviso = avisoDAO.existeAvisoPendiente(
                cliente.getIdUsuario(),
                producto.getIdProducto());

        if (existeAviso) {
            throw new IllegalStateException(
                    "Ya tienes una solicitud pendiente para este producto.");
        }

        //Crear y registrar el aviso.

        AvisoDisponibilidad aviso =
                new AvisoDisponibilidad(cliente, producto);

        avisoDAO.insertar(aviso);

        return aviso;
    }
    
    //Marca un aviso como notificado.

    public void marcarNotificado(
            AvisoDisponibilidad aviso) throws SQLException {

        if (aviso == null) {
            throw new IllegalArgumentException(
                    "El aviso no puede ser nulo.");
        }

        if (aviso.getIdAviso() == null) {
            throw new IllegalArgumentException(
                    "El aviso debe estar registrado.");
        }

        if (aviso.getEstado()
                != AvisoDisponibilidad.EstadoAviso.PENDIENTE) {

            throw new IllegalStateException(
                    "Solo se pueden notificar avisos pendientes.");
        }

        //Actualizar la base de datos.

        avisoDAO.marcarNotificado(aviso.getIdAviso());

        //Actualizar el objeto Java.

        aviso.marcarNotificado();
    }

    //Cancela una solicitud de disponibilidad pendiente.

    public void cancelarAviso(
            AvisoDisponibilidad aviso) throws SQLException {

        if (aviso == null) {
            throw new IllegalArgumentException(
                    "El aviso no puede ser nulo.");
        }

        if (aviso.getIdAviso() == null) {
            throw new IllegalArgumentException(
                    "El aviso debe estar registrado.");
        }

        if (aviso.getEstado()
                != AvisoDisponibilidad.EstadoAviso.PENDIENTE) {

            throw new IllegalStateException(
                    "Solo se pueden cancelar avisos pendientes.");
        }

        //Actualizar la base de datos.

        avisoDAO.cancelar(aviso.getIdAviso());

        //Actualizar el objeto Java.

        aviso.cancelar();
    }
}