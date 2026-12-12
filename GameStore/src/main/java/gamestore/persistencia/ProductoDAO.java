/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

import gamestore.modelo.Accesorio;
import gamestore.modelo.CategoriaProducto;
import gamestore.modelo.Consola;
import gamestore.modelo.Plataforma;
import gamestore.modelo.Producto;
import gamestore.modelo.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Gestiona las operaciones de persistencia del catálogo
 * y del inventario de productos.
 */
public class ProductoDAO {

    //Obtiene todos los productos registrados.
     
    public List<Producto> obtenerTodos() throws SQLException {

        String sql = """
                SELECT id_producto,
                       nombre,
                       descripcion,
                       marca,
                       precio_centimos,
                       stock,
                       disponible,
                       categoria
                FROM producto
                ORDER BY nombre COLLATE NOCASE;
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                productos.add(mapearProducto(conexion, resultado));
            }
        }

        return productos;
    }

    /**
     * Busca un producto por su identificador.
     */
    public Optional<Producto> buscarPorId(int idProducto)
            throws SQLException {

        String sql = """
                SELECT id_producto,
                       nombre,
                       descripcion,
                       marca,
                       precio_centimos,
                       stock,
                       disponible,
                       categoria
                FROM producto
                WHERE id_producto = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {
                    return Optional.of(
                            mapearProducto(conexion, resultado));
                }
            }
        }

        return Optional.empty();
    }

    //Busca productos por nombre, marca o descripción.
     
    public List<Producto> buscarPorTexto(String texto)
            throws SQLException {

        if (texto == null || texto.isBlank()) {
            return obtenerTodos();
        }

        String sql = """
                SELECT id_producto,
                       nombre,
                       descripcion,
                       marca,
                       precio_centimos,
                       stock,
                       disponible,
                       categoria
                FROM producto
                WHERE nombre LIKE ? COLLATE NOCASE
                   OR marca LIKE ? COLLATE NOCASE
                   OR descripcion LIKE ? COLLATE NOCASE
                ORDER BY nombre COLLATE NOCASE;
                """;

        List<Producto> productos = new ArrayList<>();
        String filtro = "%" + texto.trim() + "%";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, filtro);
            sentencia.setString(2, filtro);
            sentencia.setString(3, filtro);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    productos.add(mapearProducto(conexion, resultado));
                }
            }
        }

        return productos;
    }
 
    //Obtiene los productos pertenecientes a una categoría.
   
    public List<Producto> obtenerPorCategoria(
            CategoriaProducto categoria) throws SQLException {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "La categoría no puede ser nula.");
        }

        String sql = """
                SELECT id_producto,
                       nombre,
                       descripcion,
                       marca,
                       precio_centimos,
                       stock,
                       disponible,
                       categoria
                FROM producto
                WHERE categoria = ?
                ORDER BY nombre COLLATE NOCASE;
                """;

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, categoria.name());

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    productos.add(mapearProducto(conexion, resultado));
                }
            }
        }

        return productos;
    }

    //Convierte un registro de la tabla producto en su objeto Java correspondiente, recuperando también sus datos específicos.
     
    private Producto mapearProducto(
            Connection conexion,
            ResultSet resultado) throws SQLException {

        int id = resultado.getInt("id_producto");
        String nombre = resultado.getString("nombre");
        String descripcion = resultado.getString("descripcion");
        String marca = resultado.getString("marca");
        long precio = resultado.getLong("precio_centimos");
        int stock = resultado.getInt("stock");
        boolean disponible = resultado.getInt("disponible") == 1;

        CategoriaProducto categoria;

        try {
            categoria = CategoriaProducto.valueOf(
                    resultado.getString("categoria"));
        } catch (IllegalArgumentException ex) {
            throw new SQLException(
                    "Categoría de producto desconocida.", ex);
        }

        switch (categoria) {

            case VIDEOJUEGO:

                String sqlVideojuego = """
                        SELECT p.id_plataforma,
                               p.nombre AS nombre_plataforma,
                               v.genero,
                               v.clasificacion_edad
                        FROM videojuego v
                        INNER JOIN plataforma p
                            ON v.id_plataforma = p.id_plataforma
                        WHERE v.id_producto = ?;
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlVideojuego)) {

                    sentencia.setInt(1, id);

                    try (ResultSet datos = sentencia.executeQuery()) {

                        if (!datos.next()) {
                            throw new SQLException(
                                    "No se encuentran los datos del videojuego "
                                    + id);
                        }

                        Plataforma plataforma = new Plataforma(
                                datos.getInt("id_plataforma"),
                                datos.getString("nombre_plataforma")
                        );

                        return new Videojuego(
                                id,
                                nombre,
                                descripcion,
                                marca,
                                precio,
                                stock,
                                disponible,
                                plataforma,
                                datos.getString("genero"),
                                datos.getInt("clasificacion_edad")
                        );
                    }
                }

            case CONSOLA:

                String sqlConsola = """
                        SELECT p.id_plataforma,
                               p.nombre AS nombre_plataforma,
                               c.modelo,
                               c.almacenamiento_gb
                        FROM consola c
                        INNER JOIN plataforma p
                            ON c.id_plataforma = p.id_plataforma
                        WHERE c.id_producto = ?;
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlConsola)) {

                    sentencia.setInt(1, id);

                    try (ResultSet datos = sentencia.executeQuery()) {

                        if (!datos.next()) {
                            throw new SQLException(
                                    "No se encuentran los datos de la consola "
                                    + id);
                        }

                        Plataforma plataforma = new Plataforma(
                                datos.getInt("id_plataforma"),
                                datos.getString("nombre_plataforma")
                        );

                        return new Consola(
                                id,
                                nombre,
                                descripcion,
                                marca,
                                precio,
                                stock,
                                disponible,
                                plataforma,
                                datos.getString("modelo"),
                                datos.getInt("almacenamiento_gb")
                        );
                    }
                }

            case ACCESORIO:

                String sqlAccesorio = """
                        SELECT tipo
                        FROM accesorio
                        WHERE id_producto = ?;
                        """;

                String tipo;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlAccesorio)) {

                    sentencia.setInt(1, id);

                    try (ResultSet datos = sentencia.executeQuery()) {

                        if (!datos.next()) {
                            throw new SQLException(
                                    "No se encuentran los datos del accesorio "
                                    + id);
                        }

                        tipo = datos.getString("tipo");
                    }
                }

                List<Plataforma> compatibles =
                        obtenerPlataformasCompatibles(conexion, id);

                if (compatibles.isEmpty()) {
                    throw new SQLException(
                            "El accesorio " + id
                            + " no tiene plataformas compatibles.");
                }

                return new Accesorio(
                        id,
                        nombre,
                        descripcion,
                        marca,
                        precio,
                        stock,
                        disponible,
                        tipo,
                        compatibles
                );

            default:
                throw new SQLException(
                        "Categoría de producto no soportada: " + categoria);
        }
    }

    //Recupera las plataformas compatibles con un accesorio.
     
    private List<Plataforma> obtenerPlataformasCompatibles(
            Connection conexion,
            int idProducto) throws SQLException {

        String sql = """
                SELECT p.id_plataforma,
                       p.nombre
                FROM accesorio_plataforma ap
                INNER JOIN plataforma p
                    ON ap.id_plataforma = p.id_plataforma
                WHERE ap.id_producto = ?
                ORDER BY p.nombre;
                """;

        List<Plataforma> plataformas = new ArrayList<>();

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idProducto);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    plataformas.add(new Plataforma(
                            resultado.getInt("id_plataforma"),
                            resultado.getString("nombre")
                    ));
                }
            }
        }

        return plataformas;
    }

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
    
    //Actualiza la cantidad de unidades de un producto en el inventario.

    public void actualizarStock(
            int idProducto,
            int nuevoStock) throws SQLException {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        if (nuevoStock < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo.");
        }

        String sql = """
                UPDATE producto
                SET stock = ?
                WHERE id_producto = ?;
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, nuevoStock);
            sentencia.setInt(2, idProducto);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se encuentra el producto con ID " + idProducto);
            }
        }
    }
}