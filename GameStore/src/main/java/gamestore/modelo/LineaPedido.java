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
 *Representa una línea de un pedido de GameStore.
 */
public class LineaPedido {

    private Integer idLinea;
    private Producto producto;
    private int cantidad;
    private long precioUnitarioCentimos;

    //Constructor para crear una línea de pedido nueva. El precio se obtiene del producto en el momento de la compra.
     
    public LineaPedido(Producto producto, int cantidad) {
        this(null, producto, cantidad,
                producto != null ? producto.getPrecioCentimos() : 0);
    }

    
    //Constructor para recuperar una línea de pedido existente.
    
    public LineaPedido(
            Integer idLinea,
            Producto producto,
            int cantidad,
            long precioUnitarioCentimos) {

        if (idLinea != null && idLinea <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo.");
        }

        this.idLinea = idLinea;
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitarioCentimos(precioUnitarioCentimos);
    }

    public Integer getIdLinea() {
        return idLinea;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public long getPrecioUnitarioCentimos() {
        return precioUnitarioCentimos;
    }

    public void asignarIdLinea(int idLinea) {
        if (idLinea <= 0) {
            throw new IllegalArgumentException("El identificador debe ser positivo.");
        }
        if (this.idLinea != null) {
            throw new IllegalStateException("La línea ya tiene un identificador.");
        }
        this.idLinea = idLinea;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        this.producto = producto;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public void setPrecioUnitarioCentimos(long precioUnitarioCentimos) {
        if (precioUnitarioCentimos < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.precioUnitarioCentimos = precioUnitarioCentimos;
    }

    //Calcula el importe total de esta línea en céntimos.
    
    public long calcularSubtotalCentimos() {
        return Math.multiplyExact(precioUnitarioCentimos, cantidad);
    }

    @Override
    public String toString() {
        return producto.getNombre()
                + " x" + cantidad
                + " = " + calcularSubtotalCentimos() + " céntimos";
    }
}