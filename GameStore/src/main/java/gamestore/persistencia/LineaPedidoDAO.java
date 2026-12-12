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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestiona las operaciones de persistencia de las líneas de pedido.
 */
public class LineaPedidoDAO {

    //Inserta una línea dentro de un pedido existente.
    //Devuelve el identificador generado para la línea.
     
    public int insertar(
            Connection conexion,
            int idPedido,
            LineaPedido linea) throws SQLException {

        if (conexion == null) {
            throw new IllegalArgumentException(
                    "La conexión no puede ser nula.");
        }

        if (idPedido <= 0 || linea == null) {
            throw new IllegalArgumentException(
                    "Los datos de la línea de pedido no son válidos.");
        }

        Integer idProducto = linea.getProducto().getIdProducto();

        if (idProducto == null) {
            throw new IllegalArgumentException(
                    "El producto debe estar registrado en la base de datos.");
        }

        String sql = """
                INSERT INTO linea_pedido (
                    id_pedido,
                    id_producto,
                    cantidad,
                    precio_unitario_centimos
                )
                VALUES (?, ?, ?, ?);
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idPedido);
            sentencia.setInt(2, idProducto);
            sentencia.setInt(3, linea.getCantidad());
            sentencia.setLong(4, linea.getPrecioUnitarioCentimos());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo insertar la línea del pedido.");
            }
        }

        String sqlId = "SELECT last_insert_rowid();";

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sqlId);
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }

        throw new SQLException(
                "No se pudo recuperar el identificador de la línea.");
    }
}
