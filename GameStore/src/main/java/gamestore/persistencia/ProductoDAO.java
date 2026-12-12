/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Gestiona las operaciones de persistencia del inventario.
 */
public class ProductoDAO {

    //Consulta las unidades disponibles de un producto.
     
    public int obtenerStock(Connection conexion, int idProducto)
            throws SQLException {

        String sql = """
                SELECT stock
                FROM producto
                WHERE id_producto = ?;
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("stock");
                }
            }
        }

        throw new SQLException(
                "No se encuentra el producto con ID " + idProducto);
    }

    
    //Reduce el stock si existen unidades suficientes.
     //Devuelve true si se ha actualizado correctamente.
    
    public boolean reducirStock(
            Connection conexion,
            int idProducto,
            int cantidad) throws SQLException {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero.");
        }

        String sql = """
                UPDATE producto
                SET stock = stock - ?
                WHERE id_producto = ?
                  AND stock >= ?;
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cantidad);
            sentencia.setInt(2, idProducto);
            sentencia.setInt(3, cantidad);

            return sentencia.executeUpdate() == 1;
        }
    }

    //Devuelve unidades al inventario.
     
    public void aumentarStock(
            Connection conexion,
            int idProducto,
            int cantidad) throws SQLException {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero.");
        }

        String sql = """
                UPDATE producto
                SET stock = stock + ?
                WHERE id_producto = ?;
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, cantidad);
            sentencia.setInt(2, idProducto);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se encuentra el producto con ID " + idProducto);
            }
        }
    }
}