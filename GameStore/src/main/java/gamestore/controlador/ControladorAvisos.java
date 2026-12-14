/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.controlador;

/**
 *
 * @author david
 */

import gamestore.modelo.AvisoDisponibilidad;
import gamestore.modelo.Cliente;
import gamestore.modelo.Producto;
import gamestore.servicio.ServicioAvisosDisponibilidad;

import java.sql.SQLException;

/**
 * Gestiona las operaciones relacionadas con los avisos de disponibilidad.
 */
public class ControladorAvisos {

    private final ServicioAvisosDisponibilidad servicioAvisos;

    public ControladorAvisos() {
        this.servicioAvisos = new ServicioAvisosDisponibilidad();
    }

    //Registra una solicitud de aviso de disponibilidad.

    public AvisoDisponibilidad solicitarAviso(
            Cliente cliente,
            Producto producto) throws SQLException {

        return servicioAvisos.solicitarAviso(
                cliente,
                producto);
    }

    //Marca un aviso como notificado.

    public void marcarNotificado(
            AvisoDisponibilidad aviso) throws SQLException {

        servicioAvisos.marcarNotificado(aviso);
    }

    //Cancela una solicitud de disponibilidad pendiente.

    public void cancelarAviso(
            AvisoDisponibilidad aviso) throws SQLException {

        servicioAvisos.cancelarAviso(aviso);
    }
}
