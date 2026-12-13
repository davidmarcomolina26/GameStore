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
import gamestore.persistencia.AvisoDisponibilidadDAO;

import java.sql.SQLException;

import gamestore.modelo.Producto;
import java.util.List;

import gamestore.modelo.Promocion;
import gamestore.persistencia.PromocionDAO;

import gamestore.modelo.Pedido;
import gamestore.persistencia.PedidoDAO;

import gamestore.modelo.ResumenVentas;
import java.time.LocalDate;

/**
 * Gestiona la lógica de negocio de las operaciones administrativas.
 */
public class ServicioAdministracion {

    private final ProductoDAO productoDAO;
    private final AvisoDisponibilidadDAO avisoDAO;
    private final PromocionDAO promocionDAO;
    private final PedidoDAO pedidoDAO;
    
    
    public ServicioAdministracion()
    {
        this.productoDAO = new ProductoDAO();
        this.avisoDAO = new AvisoDisponibilidadDAO();
        this.promocionDAO = new PromocionDAO();
        this.pedidoDAO = new PedidoDAO();
       
    }

    //Actualiza el stock de un producto.
    //Esta operación solamente puede realizarla un administrador activo.
    //Si se repone un producto agotado, se notifican los avisos pendientes.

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

        //Consultar el stock actual del producto.

        Producto productoActual = productoDAO.buscarPorId(idProducto)
                .orElse(null);

        if (productoActual == null) {
            throw new SQLException(
                    "No se encuentra el producto indicado.");
        }

        int stockAnterior = productoActual.getStock();

        //Actualizar el inventario en la base de datos.

        productoDAO.actualizarStock(idProducto, nuevoStock);

        //Notificar los avisos pendientes si el producto estaba agotado
        //y ahora vuelve a tener unidades disponibles.

        if (stockAnterior == 0 && nuevoStock > 0) {
            avisoDAO.marcarPendientesPorProducto(idProducto);
        }
    }

    //Obtiene todos los productos registrados en el inventario.
    //Esta operación solamente puede realizarla un administrador activo.

    public List<Producto> obtenerInventario(
            Usuario administrador) throws SQLException {

        validarAdministrador(administrador);

        //Recuperar los productos de la base de datos.

        return productoDAO.obtenerTodos();
    }
    
    //Registra un producto nuevo en el catálogo.
    //Esta operación solamente puede realizarla un administrador activo.

    public void registrarProducto(
            Usuario administrador,
            Producto producto) throws SQLException {

        validarAdministrador(administrador);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo.");
        }

        if (producto.getIdProducto() != null) {
            throw new IllegalArgumentException(
                    "El producto ya está registrado.");
        }

        //Registrar el producto y sus datos específicos en la base de datos.

        productoDAO.insertar(producto);
    }
    
    //Modifica un producto existente del catálogo.
    //Esta operación solamente puede realizarla un administrador activo.
    //Si el producto vuelve a tener stock, se notifican los avisos pendientes.

    public void actualizarProducto(
            Usuario administrador,
            Producto producto) throws SQLException {

        validarAdministrador(administrador);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo.");
        }

        if (producto.getIdProducto() == null) {
            throw new IllegalArgumentException(
                    "El producto debe estar registrado.");
        }

        //Consultar el producto actual para comprobar su stock.

        Producto productoActual = productoDAO.buscarPorId(
                producto.getIdProducto()).orElse(null);

        if (productoActual == null) {
            throw new SQLException(
                    "No se encuentra el producto que se desea modificar.");
        }

        int stockAnterior = productoActual.getStock();

        //Actualizar los datos del producto en la base de datos.

        productoDAO.actualizar(producto);

        //Notificar los avisos pendientes si el producto estaba agotado
        //y ahora vuelve a tener unidades disponibles.

        if (stockAnterior == 0 && producto.getStock() > 0) {
            avisoDAO.marcarPendientesPorProducto(
                    producto.getIdProducto());
        }
    }
    
    //Registra una nueva promoción en GameStore.
    //Esta operación solamente puede realizarla un administrador activo.

    public void registrarPromocion(
            Usuario administrador,
            Promocion promocion) throws SQLException {

        validarAdministrador(administrador);

        if (promocion == null) {
            throw new IllegalArgumentException(
                    "La promoción no puede ser nula.");
        }

        if (promocion.getIdPromocion() != null) {
            throw new IllegalArgumentException(
                    "La promoción ya está registrada.");
        }

        //Registrar la promoción en la base de datos.

        promocionDAO.insertar(promocion);
    }
    
    //Obtiene todas las promociones registradas.
    //Esta operación solamente puede realizarla un administrador activo.

    public List<Promocion> obtenerPromociones(
            Usuario administrador) throws SQLException {

        validarAdministrador(administrador);

        //Recuperar las promociones de la base de datos.

        return promocionDAO.obtenerTodas();
    }

    //Modifica una promoción existente.
    //Esta operación solamente puede realizarla un administrador activo.

    public void actualizarPromocion(
            Usuario administrador,
            Promocion promocion) throws SQLException {

        validarAdministrador(administrador);

        if (promocion == null) {
            throw new IllegalArgumentException(
                    "La promoción no puede ser nula.");
        }

        if (promocion.getIdPromocion() == null) {
            throw new IllegalArgumentException(
                    "La promoción debe estar registrada.");
        }

        //Actualizar la promoción en la base de datos.

        promocionDAO.actualizar(promocion);
    }

    //Activa o desactiva una promoción existente.
    //Esta operación solamente puede realizarla un administrador activo.

    public void cambiarEstadoPromocion(
            Usuario administrador,
            int idPromocion,
            boolean activa) throws SQLException {

        validarAdministrador(administrador);

        if (idPromocion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la promoción debe ser positivo.");
        }

        //Actualizar el estado de la promoción en la base de datos.

        promocionDAO.cambiarEstado(idPromocion, activa);
    }
    
    
    //Obtiene todos los pedidos registrados en GameStore.
    //Esta operación solamente puede realizarla un administrador activo.

    public List<Pedido> obtenerTodosPedidos(
            Usuario administrador) throws SQLException {

        validarAdministrador(administrador);

        //Recuperar todos los pedidos de la base de datos.

        return pedidoDAO.obtenerTodos();
    }
    
    //Obtiene un resumen de las ventas de GameStore durante un periodo.
    //Esta operación solamente puede realizarla un administrador activo.

    public ResumenVentas obtenerResumenVentas(
            Usuario administrador,
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {

        validarAdministrador(administrador);

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas no pueden ser nulas.");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la de inicio.");
        }

        //Recuperar las estadísticas de ventas desde la base de datos.

        return pedidoDAO.obtenerResumenVentas(
                fechaInicio,
                fechaFin);
    }
    
    //Activa o desactiva un producto del catálogo.
    //Esta operación solamente puede realizarla un administrador activo.

    public void cambiarDisponibilidad(
            Usuario administrador,
            int idProducto,
            boolean disponible) throws SQLException {

        validarAdministrador(administrador);

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser positivo.");
        }

        //Actualizar la disponibilidad del producto en la base de datos.

        productoDAO.cambiarDisponibilidad(idProducto, disponible);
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