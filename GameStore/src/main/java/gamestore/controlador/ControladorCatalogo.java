/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.controlador;

/**
 *
 * @author david
 */


import gamestore.modelo.CategoriaProducto;
import gamestore.modelo.Producto;
import gamestore.servicio.ServicioCatalogo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Gestiona las operaciones relacionadas con el catálogo de GameStore.
 */
public class ControladorCatalogo {

    private final ServicioCatalogo servicioCatalogo;

    public ControladorCatalogo() {
        this.servicioCatalogo = new ServicioCatalogo();
    }

    //Obtiene todos los productos disponibles del catálogo.

    public List<Producto> obtenerCatalogo() throws SQLException {

        return servicioCatalogo.obtenerCatalogo();
    }

    //Busca un producto por su identificador.

    public Optional<Producto> buscarProductoPorId(int idProducto)
            throws SQLException {

        return servicioCatalogo.buscarProductoPorId(idProducto);
    }

    //Busca productos por nombre, marca o descripción.

    public List<Producto> buscarProductos(String texto)
            throws SQLException {

        return servicioCatalogo.buscarProductos(texto);
    }

    //Obtiene los productos disponibles de una categoría.

    public List<Producto> obtenerProductosPorCategoria(
            CategoriaProducto categoria) throws SQLException {

        return servicioCatalogo.obtenerProductosPorCategoria(categoria);
    }
}