/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.CategoriaProducto;
import gamestore.modelo.Promocion;
import gamestore.modelo.TipoDescuento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.sql.Types;

/**
 * Gestiona las operaciones de consulta de las promociones.
 */
public class PromocionDAO {

    //Obtiene todas las promociones registradas.
     
    public List<Promocion> obtenerTodas() throws SQLException {

        String sql = """
                SELECT id_promocion,
                       nombre,
                       descripcion,
                       tipo_descuento,
                       valor_descuento,
                       fecha_inicio,
                       fecha_fin,
                       categoria_objetivo,
                       id_producto_objetivo,
                       activa
                FROM promocion
                ORDER BY fecha_inicio DESC;
                """;

        List<Promocion> promociones = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                promociones.add(mapearPromocion(resultado));
            }
        }

        return promociones;
    }

    //Busca una promoción por su identificador.
     
    public Optional<Promocion> buscarPorId(int idPromocion)
            throws SQLException {

        String sql = """
                SELECT id_promocion,
                       nombre,
                       descripcion,
                       tipo_descuento,
                       valor_descuento,
                       fecha_inicio,
                       fecha_fin,
                       categoria_objetivo,
                       id_producto_objetivo,
                       activa
                FROM promocion
                WHERE id_promocion = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idPromocion);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(mapearPromocion(resultado));
                }
            }
        }

        return Optional.empty();
    }

    
    //Convierte un registro de la base de datos en un objeto Promocion.
    
    private Promocion mapearPromocion(ResultSet resultado)
            throws SQLException {

        String tipoBD = resultado.getString("tipo_descuento");

        TipoDescuento tipo;

        switch (tipoBD) {
            case "PERCENTAGE" ->
                    tipo = TipoDescuento.PORCENTAJE;

            case "FIXED" ->
                    tipo = TipoDescuento.IMPORTE_FIJO;

            default -> throw new SQLException(
                    "Tipo de descuento desconocido: " + tipoBD);
        }

        String categoriaBD =
                resultado.getString("categoria_objetivo");

        CategoriaProducto categoria = categoriaBD == null
                ? null
                : CategoriaProducto.valueOf(categoriaBD);

        int idProducto = resultado.getInt("id_producto_objetivo");

        Integer idProductoObjetivo = resultado.wasNull()
                ? null
                : idProducto;

        return new Promocion(
                resultado.getInt("id_promocion"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                tipo,
                resultado.getLong("valor_descuento"),
                LocalDate.parse(resultado.getString("fecha_inicio")),
                LocalDate.parse(resultado.getString("fecha_fin")),
                categoria,
                idProductoObjetivo,
                resultado.getInt("activa") == 1
        );
    }
    
    //Registra una nueva promoción en la base de datos.

    public void insertar(Promocion promocion) throws SQLException {

        if (promocion == null) {
            throw new IllegalArgumentException(
                    "La promoción no puede ser nula.");
        }

        if (promocion.getIdPromocion() != null) {
            throw new IllegalArgumentException(
                    "La promoción ya está registrada.");
        }

        String sql = """
                INSERT INTO promocion (
                    nombre,
                    descripcion,
                    tipo_descuento,
                    valor_descuento,
                    fecha_inicio,
                    fecha_fin,
                    categoria_objetivo,
                    id_producto_objetivo,
                    activa
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, promocion.getNombre());

            sentencia.setString(2, promocion.getDescripcion());

            //Convertir el tipo de descuento al formato de SQLite.

            String tipoBD = promocion.getTipoDescuento()
                    == TipoDescuento.PORCENTAJE
                    ? "PERCENTAGE" : "FIXED";

            sentencia.setString(3, tipoBD);
            sentencia.setLong(4, promocion.getValorDescuento());
            sentencia.setString(5, promocion.getFechaInicio().toString());
            sentencia.setString(6, promocion.getFechaFin().toString());

            //Guardar el objetivo de la promoción.

            if (promocion.getCategoriaObjetivo() == null) {
                sentencia.setNull(7, Types.VARCHAR);
            } else {
                sentencia.setString(
                        7, promocion.getCategoriaObjetivo().name());
            }

            if (promocion.getIdProductoObjetivo() == null) {
                sentencia.setNull(8, Types.INTEGER);
            } else {
                sentencia.setInt(
                        8, promocion.getIdProductoObjetivo());
            }

            sentencia.setInt(9, promocion.isActiva() ? 1 : 0);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar la promoción.");
            }

            //Recuperar el identificador generado por SQLite.

            try (PreparedStatement consulta =
                         conexion.prepareStatement(
                                 "SELECT last_insert_rowid();");
                 ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    promocion.asignarIdPromocion(resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo recuperar el ID de la promoción.");
                }
            }
        }
    }
    
    //Modifica una promoción existente en la base de datos.

    public void actualizar(Promocion promocion) throws SQLException {

        if (promocion == null) {
            throw new IllegalArgumentException(
                    "La promoción no puede ser nula.");
        }

        if (promocion.getIdPromocion() == null) {
            throw new IllegalArgumentException(
                    "La promoción debe estar registrada.");
        }

        String sql = """
                UPDATE promocion
                SET nombre = ?,
                    descripcion = ?,
                    tipo_descuento = ?,
                    valor_descuento = ?,
                    fecha_inicio = ?,
                    fecha_fin = ?,
                    categoria_objetivo = ?,
                    id_producto_objetivo = ?,
                    activa = ?
                WHERE id_promocion = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, promocion.getNombre());
            sentencia.setString(2, promocion.getDescripcion());

            //Convertir el tipo de descuento al formato de SQLite.

            String tipoBD = promocion.getTipoDescuento()
                    == TipoDescuento.PORCENTAJE
                    ? "PERCENTAGE" : "FIXED";

            sentencia.setString(3, tipoBD);
            sentencia.setLong(4, promocion.getValorDescuento());
            sentencia.setString(5, promocion.getFechaInicio().toString());
            sentencia.setString(6, promocion.getFechaFin().toString());

            //Actualizar el objetivo de la promoción.

            if (promocion.getCategoriaObjetivo() == null) {
                sentencia.setNull(7, Types.VARCHAR);
            } else {
                sentencia.setString(
                        7, promocion.getCategoriaObjetivo().name());
            }

            if (promocion.getIdProductoObjetivo() == null) {
                sentencia.setNull(8, Types.INTEGER);
            } else {
                sentencia.setInt(
                        8, promocion.getIdProductoObjetivo());
            }

            sentencia.setInt(9, promocion.isActiva() ? 1 : 0);
            sentencia.setInt(10, promocion.getIdPromocion());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se encuentra la promoción que se desea modificar.");
            }
        }
    }

    //Activa o desactiva una promoción existente.

    public void cambiarEstado(int idPromocion, boolean activa)
            throws SQLException {

        if (idPromocion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        String sql = """
                UPDATE promocion
                SET activa = ?
                WHERE id_promocion = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, activa ? 1 : 0);
            sentencia.setInt(2, idPromocion);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se encuentra la promoción indicada.");
            }
        }
    }
}
