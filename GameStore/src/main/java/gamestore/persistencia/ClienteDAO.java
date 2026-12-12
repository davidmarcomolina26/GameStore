/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Gestiona las operaciones de consulta de los clientes.
 */
public class ClienteDAO {

    //Busca un cliente por su identificador de usuario.
     
    public Optional<Cliente> buscarPorId(int idUsuario)
            throws SQLException {

        String sql = """
                SELECT u.id_usuario,
                       u.correo,
                       u.contrasena_hash,
                       u.activo,
                       c.nombre,
                       c.apellidos,
                       c.telefono
                FROM usuario u
                INNER JOIN cliente c
                    ON u.id_usuario = c.id_usuario
                WHERE u.id_usuario = ?
                  AND u.rol = 'CLIENTE';
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    Cliente cliente = new Cliente(
                            resultado.getInt("id_usuario"),
                            resultado.getString("correo"),
                            resultado.getString("contrasena_hash"),
                            resultado.getInt("activo") == 1,
                            resultado.getString("nombre"),
                            resultado.getString("apellidos"),
                            resultado.getString("telefono")
                    );

                    return Optional.of(cliente);
                }
            }
        }

        return Optional.empty();
    }

    //Busca un cliente por su dirección de correo electrónico.
     
    public Optional<Cliente> buscarPorCorreo(String correo)
            throws SQLException {

        String sql = """
                SELECT u.id_usuario,
                       u.correo,
                       u.contrasena_hash,
                       u.activo,
                       c.nombre,
                       c.apellidos,
                       c.telefono
                FROM usuario u
                INNER JOIN cliente c
                    ON u.id_usuario = c.id_usuario
                WHERE u.correo = ?
                  AND u.rol = 'CLIENTE';
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    Cliente cliente = new Cliente(
                            resultado.getInt("id_usuario"),
                            resultado.getString("correo"),
                            resultado.getString("contrasena_hash"),
                            resultado.getInt("activo") == 1,
                            resultado.getString("nombre"),
                            resultado.getString("apellidos"),
                            resultado.getString("telefono")
                    );

                    return Optional.of(cliente);
                }
            }
        }

        return Optional.empty();
    }
}