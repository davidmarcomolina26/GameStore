/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.servicio;

/**
 *
 * @author david
 */

import gamestore.modelo.LineaPedido;
import gamestore.modelo.Producto;
import gamestore.modelo.Promocion;
import gamestore.persistencia.PromocionDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la lógica de negocio relacionada con las promociones.
 */
public class ServicioPromociones {

    private final PromocionDAO promocionDAO;

    public ServicioPromociones() {
        this.promocionDAO = new PromocionDAO();
    }

    //Obtiene las promociones vigentes en una fecha determinada.
 
    public List<Promocion> obtenerPromocionesVigentes(LocalDate fecha)
            throws SQLException {

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha no puede ser nula.");
        }

        return promocionDAO.obtenerTodas()
                .stream()
                .filter(promocion -> promocion.estaVigente(fecha))
                .toList();
    }

    //Obtiene las promociones vigentes que pueden aplicarse a alguno de los productos de un pedido.

    public List<Promocion> obtenerPromocionesAplicables(
            List<LineaPedido> lineas,
            LocalDate fecha) throws SQLException {

        validarLineas(lineas);

        List<Promocion> vigentes =
                obtenerPromocionesVigentes(fecha);

        List<Promocion> aplicables = new ArrayList<>();

        for (Promocion promocion : vigentes) {

            boolean aplicable = lineas.stream()
                    .anyMatch(linea ->
                            esAplicable(promocion, linea.getProducto()));

            if (aplicable) {
                aplicables.add(promocion);
            }
        }

        return List.copyOf(aplicables);
    }

    //Comprueba si una promoción puede aplicarse a un producto.
    //Una promoción sin categoría ni producto objetivo se considera general
    
    public boolean esAplicable(
            Promocion promocion,
            Producto producto) {

        if (promocion == null || producto == null) {
            return false;
        }

        if (promocion.getIdProductoObjetivo() != null) {
            return promocion.getIdProductoObjetivo()
                    .equals(producto.getIdProducto());
        }

        if (promocion.getCategoriaObjetivo() != null) {
            return promocion.getCategoriaObjetivo()
                    == producto.getCategoria();
        }

        return true;
    }

    //Calcula el descuento de una promoción sobre las líneas del pedido a las que realmente se aplica.
    //El resultado se expresa en céntimos.
  
    public long calcularDescuentoCentimos(
            Promocion promocion,
            List<LineaPedido> lineas,
            LocalDate fecha) {

        if (promocion == null) {
            return 0;
        }

        validarLineas(lineas);

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha no puede ser nula.");
        }

        if (!promocion.estaVigente(fecha)) {
            return 0;
        }

        long subtotalAplicable = 0;

        for (LineaPedido linea : lineas) {

            if (esAplicable(promocion, linea.getProducto())) {

                subtotalAplicable = Math.addExact(
                        subtotalAplicable,
                        linea.calcularSubtotalCentimos()
                );
            }
        }

        return promocion.calcularDescuentoCentimos(
                subtotalAplicable);
    }

    //Comprueba que las líneas del pedido sean válidas.
    
    private void validarLineas(List<LineaPedido> lineas) {

        if (lineas == null) {
            throw new IllegalArgumentException(
                    "La lista de líneas no puede ser nula.");
        }

        if (lineas.stream().anyMatch(linea -> linea == null)) {
            throw new IllegalArgumentException(
                    "Las líneas del pedido no pueden ser nulas.");
        }
    }
}