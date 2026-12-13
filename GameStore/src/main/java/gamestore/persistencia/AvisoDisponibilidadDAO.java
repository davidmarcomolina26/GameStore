/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.AvisoDisponibilidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;

/**
 * Gestiona las operaciones de persistencia de los avisos
 * de disponibilidad.
 */
public class AvisoDisponibilidadDAO {

    //Registra una nueva solicitud de disponibilidad.
    
    public void insertar(AvisoDisponibilidad aviso) throws SQLException {

        if (aviso == null) {
            throw new IllegalArgumentException(
                    "El aviso no puede ser nulo.");
        }

        if (aviso.getIdAviso() != null) {
            throw new IllegalArgumentException(
                    "El aviso ya está registrado.");
        }

        if (aviso.getCliente().getIdUsuario() == null
                || aviso.getProducto().getIdProducto() == null) {
            throw new IllegalArgumentException(
                    "El cliente y el producto deben estar registrados.");
        }

        if (aviso.getEstado() != AvisoDisponibilidad.EstadoAviso.PENDIENTE) {
            throw new IllegalArgumentException(
                    "Una solicitud nueva debe estar pendiente.");
        }

        String sql = """
                INSERT INTO aviso_disponibilidad (
                    id_cliente,
                    id_producto,
                    fecha_solicitud,
                    fecha_notificacion,
                    estado
                )
                VALUES (?, ?, ?, ?, ?);
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(sql)) {

                sentencia.setInt(1, aviso.getCliente().getIdUsuario());
                sentencia.setInt(2, aviso.getProducto().getIdProducto());
                sentencia.setString(
                        3, aviso.getFechaSolicitud().toString());
                sentencia.setNull(4, Types.VARCHAR);
                sentencia.setString(5, aviso.getEstado().name());

                sentencia.executeUpdate();
            }

            try (PreparedStatement sentencia =
                         conexion.prepareStatement(
                                 "SELECT last_insert_rowid();");
                 ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    aviso.asignarIdAviso(resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo recuperar el identificador del aviso.");
                }
            }
        }
    }

    //Marca como notificado un aviso que estaba pendiente.
     
    public void marcarNotificado(int idAviso) throws SQLException {

        if (idAviso <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        String sql = """
                UPDATE aviso_disponibilidad
                SET estado = 'NOTIFICADO',
                    fecha_notificacion = ?
                WHERE id_aviso = ?
                  AND estado = 'PENDIENTE';
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, LocalDateTime.now().toString());
            sentencia.setInt(2, idAviso);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo notificar el aviso. "
                        + "Puede que no exista o ya no esté pendiente.");
            }
        }
    }

    //Cancela una solicitud que todavía está pendiente.
     
    public void cancelar(int idAviso) throws SQLException {

        if (idAviso <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        String sql = """
                UPDATE aviso_disponibilidad
                SET estado = 'CANCELADO'
                WHERE id_aviso = ?
                  AND estado = 'PENDIENTE';
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idAviso);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo cancelar el aviso. "
                        + "Puede que no exista o ya no esté pendiente.");
            }
        }
    }
    
    //Marca como notificados todos los avisos pendientes de un producto.

    public int marcarPendientesPorProducto(int idProducto)
            throws SQLException {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser positivo.");
        }

        String sql = """
                UPDATE aviso_disponibilidad
                SET estado = 'NOTIFICADO',
                    fecha_notificacion = ?
                WHERE id_producto = ?
                  AND estado = 'PENDIENTE';
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, LocalDateTime.now().toString());
            sentencia.setInt(2, idProducto);

            return sentencia.executeUpdate();
        }
    }
    
        //Comprueba si un cliente ya tiene un aviso pendiente para un producto.

    public boolean existeAvisoPendiente(
            int idCliente,
            int idProducto) throws SQLException {

        if (idCliente <= 0 || idProducto <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores deben ser positivos.");
        }

        String sql = """
                SELECT 1
                FROM aviso_disponibilidad
                WHERE id_cliente = ?
                  AND id_producto = ?
                  AND estado = 'PENDIENTE'
                LIMIT 1;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idCliente);
            sentencia.setInt(2, idProducto);

            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        }
    }
}
