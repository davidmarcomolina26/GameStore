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

public class PruebaConexion {

    public static void main(String[] args) {

        String sql = "SELECT COUNT(*) FROM producto";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia =
                     conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            System.out.println("CONEXION CON SQLITE ESTABLECIDA");

            if (resultado.next()) {
                int totalProductos = resultado.getInt(1);

                System.out.println(
                    "Productos registrados: " + totalProductos
                );
            }

        } catch (SQLException e) {
            System.err.println("ERROR AL CONECTAR CON SQLITE");
            e.printStackTrace();
        }
    }
}
