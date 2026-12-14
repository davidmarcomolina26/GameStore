/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.controlador;

/**
 *
 * @author david
 */

import gamestore.modelo.Producto;
import gamestore.modelo.Promocion;
import gamestore.modelo.Pedido;
import gamestore.modelo.ResumenVentas;
import gamestore.modelo.Usuario;
import gamestore.servicio.ServicioAdministracion;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestiona las operaciones administrativas de GameStore.
 */
public class ControladorAdministracion {

    private final ServicioAdministracion servicioAdministracion;

    public ControladorAdministracion() {
        this.servicioAdministracion = new ServicioAdministracion();
    }

    //Obtiene todos los productos registrados en el inventario.

    public List<Producto> obtenerInventario(
            Usuario administrador) throws SQLException {

        return servicioAdministracion.obtenerInventario(administrador);
    }

    //Actualiza el stock de un producto.

    public void actualizarStock(
            Usuario administrador,
            int idProducto,
            int nuevoStock) throws SQLException {

        servicioAdministracion.actualizarStock(
                administrador,
                idProducto,
                nuevoStock);
    }

    //Registra un producto nuevo en el catálogo.

    public void registrarProducto(
            Usuario administrador,
            Producto producto) throws SQLException {

        servicioAdministracion.registrarProducto(
                administrador,
                producto);
    }

    //Modifica un producto existente del catálogo.

    public void actualizarProducto(
            Usuario administrador,
            Producto producto) throws SQLException {

        servicioAdministracion.actualizarProducto(
                administrador,
                producto);
    }

    //Activa o desactiva un producto del catálogo.

    public void cambiarDisponibilidad(
            Usuario administrador,
            int idProducto,
            boolean disponible) throws SQLException {

        servicioAdministracion.cambiarDisponibilidad(
                administrador,
                idProducto,
                disponible);
    }

    //Registra una nueva promoción en GameStore.

    public void registrarPromocion(
            Usuario administrador,
            Promocion promocion) throws SQLException {

        servicioAdministracion.registrarPromocion(
                administrador,
                promocion);
    }

    //Obtiene todas las promociones registradas.

    public List<Promocion> obtenerPromociones(
            Usuario administrador) throws SQLException {

        return servicioAdministracion.obtenerPromociones(administrador);
    }

    //Modifica una promoción existente.

    public void actualizarPromocion(
            Usuario administrador,
            Promocion promocion) throws SQLException {

        servicioAdministracion.actualizarPromocion(
                administrador,
                promocion);
    }

    //Activa o desactiva una promoción.

    public void cambiarEstadoPromocion(
            Usuario administrador,
            int idPromocion,
            boolean activa) throws SQLException {

        servicioAdministracion.cambiarEstadoPromocion(
                administrador,
                idPromocion,
                activa);
    }

    //Obtiene todos los pedidos registrados en GameStore.

    public List<Pedido> obtenerTodosPedidos(
            Usuario administrador) throws SQLException {

        return servicioAdministracion.obtenerTodosPedidos(administrador);
    }

    //Obtiene un resumen de ventas durante un periodo determinado.

    public ResumenVentas obtenerResumenVentas(
            Usuario administrador,
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {

        return servicioAdministracion.obtenerResumenVentas(
                administrador,
                fechaInicio,
                fechaFin);
    }
}