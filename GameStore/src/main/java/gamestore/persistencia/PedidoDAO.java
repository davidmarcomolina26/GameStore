/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.LineaPedido;
import gamestore.modelo.Pedido;
import gamestore.modelo.Promocion;
import gamestore.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Gestiona las operaciones de persistencia de los pedidos.
 */
public class PedidoDAO {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final LineaPedidoDAO lineaPedidoDAO = new LineaPedidoDAO();

    
    //Registra un pedido completo y actualiza el inventario.
    //Todas las operaciones se realizan dentro de una única transacción.
    
    public void insertar(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getIdPedido() != null) {
            throw new IllegalArgumentException(
                    "El pedido ya está registrado.");
        }

        if (pedido.getCliente().getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe estar registrado.");
        }

        for (LineaPedido linea : pedido.getLineas()) {
            if (linea.getIdLinea() != null) {
                throw new IllegalArgumentException(
                        "Las líneas del pedido deben ser nuevas.");
            }

            if (linea.getProducto().getIdProducto() == null) {
                throw new IllegalArgumentException(
                        "Todos los productos deben estar registrados.");
            }
        }

        Promocion promocion = pedido.getPromocion();

        if (promocion != null
                && promocion.getIdPromocion() == null) {
            throw new IllegalArgumentException(
                    "La promoción debe estar registrada.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int idPedido = insertarCabecera(conexion, pedido);

                for (LineaPedido linea : pedido.getLineas()) {

                    Producto producto = linea.getProducto();
                    int idProducto = producto.getIdProducto();

                    boolean stockActualizado = productoDAO.reducirStock(
                            conexion,
                            idProducto,
                            linea.getCantidad()
                    );

                    if (!stockActualizado) {
                        throw new SQLException(
                                "Stock insuficiente para el producto: "
                                + producto.getNombre());
                    }

                    int idLinea = lineaPedidoDAO.insertar(
                            conexion,
                            idPedido,
                            linea
                    );

                    linea.asignarIdLinea(idLinea);
                }

                conexion.commit();

                pedido.asignarIdPedido(idPedido);

            } catch (SQLException | RuntimeException ex) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }

                throw ex;
            }
        }
    }

    //Inserta la cabecera del pedido y devuelve su identificador.
     
    private int insertarCabecera(
            Connection conexion,
            Pedido pedido) throws SQLException {

        String sql = """
                INSERT INTO pedido (
                    id_cliente,
                    id_promocion,
                    fecha,
                    estado,
                    subtotal_centimos,
                    descuento_centimos,
                    total_centimos
                )
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(
                    1, pedido.getCliente().getIdUsuario());

            if (pedido.getPromocion() == null) {
                sentencia.setNull(2, Types.INTEGER);
            } else {
                sentencia.setInt(
                        2, pedido.getPromocion().getIdPromocion());
            }

            sentencia.setString(3, pedido.getFecha().toString());
            sentencia.setString(4, pedido.getEstado().name());
            sentencia.setLong(5, pedido.getSubtotalCentimos());
            sentencia.setLong(6, pedido.getDescuentoCentimos());
            sentencia.setLong(7, pedido.getTotalCentimos());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar la cabecera del pedido.");
            }
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             "SELECT last_insert_rowid();");
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }

        throw new SQLException(
                "No se pudo recuperar el identificador del pedido.");
    }
}
