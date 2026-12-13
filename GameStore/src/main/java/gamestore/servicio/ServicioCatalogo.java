/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import gamestore.modelo.CategoriaProducto;
import gamestore.modelo.Producto;
import gamestore.persistencia.ProductoDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Gestiona la lógica de negocio relacionada con el catálogo
 * de productos de GameStore.
 */
public class ServicioCatalogo {

    private final ProductoDAO productoDAO;

    public ServicioCatalogo() {
        this.productoDAO = new ProductoDAO();
    }

       //Obtiene todos los productos disponibles del catálogo.

    public List<Producto> obtenerCatalogo() throws SQLException {

        return productoDAO.obtenerTodos()
                .stream()
                .filter(Producto::isDisponible)
                .toList();
    }

    //Busca un producto disponible por su identificador.

    public Optional<Producto> buscarProductoPorId(int idProducto)
            throws SQLException {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        return productoDAO.buscarPorId(idProducto)
                .filter(Producto::isDisponible);
    }

    //Busca productos disponibles por nombre, marca o descripción.

    public List<Producto> buscarProductos(String texto)
            throws SQLException {

        return productoDAO.buscarPorTexto(texto)
                .stream()
                .filter(Producto::isDisponible)
                .toList();
    }

    //Filtra los productos disponibles por categoría.

    public List<Producto> obtenerProductosPorCategoria(
            CategoriaProducto categoria) throws SQLException {

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "La categoría no puede ser nula.");
        }

        return productoDAO.obtenerPorCategoria(categoria)
                .stream()
                .filter(Producto::isDisponible)
                .toList();
    }
}