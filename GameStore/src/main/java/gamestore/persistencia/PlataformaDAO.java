/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.Plataforma;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Gestiona las operaciones de consulta sobre las plataformas.
 */
public class PlataformaDAO {

    
    //Obtiene todas las plataformas registradas.
    
    public List<Plataforma> obtenerTodas() throws SQLException {

        String sql = """
                SELECT id_plataforma, nombre
                FROM plataforma
                ORDER BY nombre;
                """;

        List<Plataforma> plataformas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Plataforma plataforma = new Plataforma(
                        resultado.getInt("id_plataforma"),
                        resultado.getString("nombre")
                );

                plataformas.add(plataforma);
            }
        }

        return plataformas;
    }
 
    //Busca una plataforma por su identificador.
     
    public Optional<Plataforma> buscarPorId(int idPlataforma)
            throws SQLException {

        String sql = """
                SELECT id_plataforma, nombre
                FROM plataforma
                WHERE id_plataforma = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idPlataforma);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    Plataforma plataforma = new Plataforma(
                            resultado.getInt("id_plataforma"),
                            resultado.getString("nombre")
                    );

                    return Optional.of(plataforma);
                }
            }
        }

        return Optional.empty();
    }
}