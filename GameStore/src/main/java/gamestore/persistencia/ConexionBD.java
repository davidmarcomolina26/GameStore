/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona las conexiones con la base de datos SQLite de GameStore.
 */
public final class ConexionBD {

    private static final Path RUTA_BD =
            Path.of("data", "gamestore.db").toAbsolutePath().normalize();

    //Constructor privado para evitar instancias innecesarias.
     
    private ConexionBD() {
    }

    
    //Obtiene una conexión con la base de datos SQLite.
    
    public static Connection obtenerConexion() throws SQLException {

        if (!Files.isRegularFile(RUTA_BD)) {
            throw new SQLException(
                    "No se encuentra la base de datos: " + RUTA_BD
            );
        }

        String ruta = RUTA_BD.toString().replace('\\', '/');
        String url = "jdbc:sqlite:" + ruta;

        Connection conexion = DriverManager.getConnection(url);

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON;");
        } catch (SQLException ex) {
            conexion.close();
            throw ex;
        }

        return conexion;
    }
}