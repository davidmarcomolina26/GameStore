/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.modelo;

/**
 *
 * @author david
 */


/**
 * Representa un resumen de las ventas de GameStore.
 */

public class ResumenVentas {

    private final int numeroPedidos;
    private final long facturacionCentimos;

    //Constructor para crear un resumen de ventas.

    public ResumenVentas(
            int numeroPedidos,
            long facturacionCentimos) {

        if (numeroPedidos < 0 || facturacionCentimos < 0) {
            throw new IllegalArgumentException(
                    "Los datos del resumen de ventas no son válidos.");
        }

        this.numeroPedidos = numeroPedidos;
        this.facturacionCentimos = facturacionCentimos;
    }

    //GETTERS

    public int getNumeroPedidos() {
        return numeroPedidos;
    }

    public long getFacturacionCentimos() {
        return facturacionCentimos;
    }

    //Calcula el importe medio de los pedidos.

    public long getTicketMedioCentimos() {

        if (numeroPedidos == 0) {
            return 0;
        }

        return Math.round(
                (double) facturacionCentimos / numeroPedidos);
    }

    @Override
    public String toString() {
        return "Resumen de ventas: "
                + numeroPedidos + " pedidos"
                + " - Facturación: " + facturacionCentimos + " céntimos";
    }
}