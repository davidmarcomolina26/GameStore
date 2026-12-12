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
}
