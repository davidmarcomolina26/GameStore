package gamestore.servicio;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author david
 */

import gamestore.modelo.Usuario;
import gamestore.persistencia.ProductoDAO;

import java.sql.SQLException;

/**
 * Gestiona la lógica de negocio de las operaciones administrativas.
 */
public class ServicioAdministracion {

    private final ProductoDAO productoDAO;

    public ServicioAdministracion() {
        this.productoDAO = new ProductoDAO();
    }

    //Actualiza el stock de un producto.
    //Esta operación solamente puede realizarla un administrador activo.

    public void actualizarStock(
            Usuario administrador,
            int idProducto,
            int nuevoStock) throws SQLException {

        validarAdministrador(administrador);

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser positivo.");
        }

        if (nuevoStock < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo.");
        }

        //Actualizar el inventario en la base de datos.

        productoDAO.actualizarStock(idProducto, nuevoStock);
    }

    //Comprueba que el usuario tenga permisos de administrador.

    private void validarAdministrador(Usuario administrador) {

        if (administrador == null) {
            throw new IllegalArgumentException(
                    "El usuario no puede ser nulo.");
        }

        if (!administrador.isActivo()) {
            throw new IllegalStateException(
                    "La cuenta del usuario está desactivada.");
        }

        if (!"ADMINISTRADOR".equals(administrador.getRol())) {
            throw new SecurityException(
                    "No tienes permisos para realizar esta operación.");
        }
    }
}
