/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.Usuario;
import gamestore.modelo.Cliente;
import gamestore.modelo.Administrador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Gestiona las operaciones de consulta de los usuarios.
 */
public class UsuarioDAO {

    //Busca un usuario mediante su correo electrónico.
     
    public Optional<Usuario> buscarPorCorreo(String correo)
            throws SQLException {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo no puede estar vacío.");
        }

        String sql = """
                SELECT u.id_usuario,
                       u.correo,
                       u.contrasena_hash,
                       u.rol,
                       u.activo,
                       c.nombre,
                       c.apellidos,
                       c.telefono
                FROM usuario u
                LEFT JOIN cliente c
                    ON u.id_usuario = c.id_usuario
                WHERE u.correo = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, correo.trim());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
            }
        }

        return Optional.empty();
    }

    //Busca un usuario mediante su identificador.
     
    public Optional<Usuario> buscarPorId(int idUsuario)
            throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        String sql = """
                SELECT u.id_usuario,
                       u.correo,
                       u.contrasena_hash,
                       u.rol,
                       u.activo,
                       c.nombre,
                       c.apellidos,
                       c.telefono
                FROM usuario u
                LEFT JOIN cliente c
                    ON u.id_usuario = c.id_usuario
                WHERE u.id_usuario = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
            }
        }

        return Optional.empty();
    }

    //Convierte un registro de la base de datos en su clase Java correspondiente.
     
    private Usuario mapearUsuario(ResultSet resultado)
            throws SQLException {

        int id = resultado.getInt("id_usuario");
        String correo = resultado.getString("correo");
        String contrasenaHash = resultado.getString("contrasena_hash");
        String rol = resultado.getString("rol");
        boolean activo = resultado.getInt("activo") == 1;

        switch (rol) {
            case "CLIENTE":
                String nombre = resultado.getString("nombre");
                String apellidos = resultado.getString("apellidos");

                if (nombre == null || apellidos == null) {
                    throw new SQLException(
                            "El usuario cliente no tiene sus datos personales registrados.");
                }

                return new Cliente(
                        id,
                        correo,
                        contrasenaHash,
                        activo,
                        nombre,
                        apellidos,
                        resultado.getString("telefono")
                );

            case "ADMINISTRADOR":
                return new Administrador(
                        id,
                        correo,
                        contrasenaHash,
                        activo
                );

            default:
                throw new SQLException(
                        "Rol de usuario desconocido: " + rol);
        }
    }

    //Registra un cliente en las tablas usuario y cliente.
    //Ambas inserciones se realizan dentro de una única transacción.
   
    public void registrarCliente(Cliente cliente) throws SQLException {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        if (cliente.getIdUsuario() != null) {
            throw new IllegalArgumentException(
                    "El cliente ya está registrado.");
        }

        String sqlUsuario = """
                INSERT INTO usuario (
                    correo,
                    contrasena_hash,
                    rol,
                    activo
                )
                VALUES (?, ?, 'CLIENTE', 1);
                """;

        String sqlCliente = """
                INSERT INTO cliente (
                    id_usuario,
                    nombre,
                    apellidos,
                    telefono
                )
                VALUES (?, ?, ?, ?);
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int idUsuario;

                // Insertar los datos generales del usuario.
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlUsuario)) {

                    sentencia.setString(1, cliente.getCorreo());
                    sentencia.setString(2, cliente.getContrasenaHash());
                    sentencia.executeUpdate();
                }

                // Recuperar el identificador generado por SQLite.
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "SELECT last_insert_rowid();");
                     ResultSet resultado = sentencia.executeQuery()) {

                    if (!resultado.next()) {
                        throw new SQLException(
                                "No se pudo recuperar el ID del usuario.");
                    }

                    idUsuario = resultado.getInt(1);
                }

                // Insertar los datos personales del cliente.
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlCliente)) {

                    sentencia.setInt(1, idUsuario);
                    sentencia.setString(2, cliente.getNombre());
                    sentencia.setString(3, cliente.getApellidos());
                    sentencia.setString(4, cliente.getTelefono());

                    sentencia.executeUpdate();
                }

                conexion.commit();

                cliente.asignarIdUsuario(idUsuario);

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
}

