/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gamestore.persistencia;

/**
 *
 * @author david
 */

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import gamestore.modelo.LineaPedido;
import gamestore.modelo.Pedido;
import gamestore.modelo.Promocion;
import gamestore.modelo.Producto;
import gamestore.modelo.EstadoPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import gamestore.modelo.Cliente;
import java.time.LocalDateTime;

import gamestore.modelo.ResumenVentas;
import java.time.LocalDate;


/**
 * Gestiona las operaciones de persistencia de los pedidos.
 */
public class PedidoDAO {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final LineaPedidoDAO lineaPedidoDAO = new LineaPedidoDAO();


    //Registra un pedido completo y actualiza el inventario.
    //Todas las operaciones se realizan dentro de una única transacción.

    public void insertar(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getIdPedido() != null) {
            throw new IllegalArgumentException(
                    "El pedido ya está registrado.");
        }

        if (pedido.getCliente().getIdUsuario() == null) {
            throw new IllegalArgumentException(
                    "El cliente debe estar registrado.");
        }

        for (LineaPedido linea : pedido.getLineas()) {
            if (linea.getIdLinea() != null) {
                throw new IllegalArgumentException(
                        "Las líneas del pedido deben ser nuevas.");
            }

            if (linea.getProducto().getIdProducto() == null) {
                throw new IllegalArgumentException(
                        "Todos los productos deben estar registrados.");
            }
        }

        Promocion promocion = pedido.getPromocion();

        if (promocion != null
                && promocion.getIdPromocion() == null) {
            throw new IllegalArgumentException(
                    "La promoción debe estar registrada.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int idPedido = insertarCabecera(conexion, pedido);

                List<Integer> idsLineas = new ArrayList<>();

                for (LineaPedido linea : pedido.getLineas()) {

                    Producto producto = linea.getProducto();
                    int idProducto = producto.getIdProducto();

                    boolean stockActualizado = productoDAO.reducirStock(
                            conexion,
                            idProducto,
                            linea.getCantidad()
                    );

                    if (!stockActualizado) {
                        throw new SQLException(
                                "Stock insuficiente para el producto: "
                                + producto.getNombre());
                    }

                    int idLinea = lineaPedidoDAO.insertar(
                            conexion,
                            idPedido,
                            linea
                    );

                    idsLineas.add(idLinea);
                }

                conexion.commit();

                // Asignar los identificadores una vez confirmada la transacción.
                for (int i = 0; i < pedido.getLineas().size(); i++) {
                    pedido.getLineas().get(i).asignarIdLinea(idsLineas.get(i));
                }

                pedido.asignarIdPedido(idPedido);

            } catch (SQLException | RuntimeException ex) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }

                throw ex;
            }
        }
    }

    //Inserta la cabecera del pedido y devuelve su identificador.

    private int insertarCabecera(
            Connection conexion,
            Pedido pedido) throws SQLException {

        String sql = """
                INSERT INTO pedido (
                    id_cliente,
                    id_promocion,
                    fecha,
                    estado,
                    subtotal_centimos,
                    descuento_centimos,
                    total_centimos
                )
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(sql)) {

            sentencia.setInt(
                    1, pedido.getCliente().getIdUsuario());

            if (pedido.getPromocion() == null) {
                sentencia.setNull(2, Types.INTEGER);
            } else {
                sentencia.setInt(
                        2, pedido.getPromocion().getIdPromocion());
            }

            sentencia.setString(3, pedido.getFecha().toString());
            sentencia.setString(4, pedido.getEstado().name());
            sentencia.setLong(5, pedido.getSubtotalCentimos());
            sentencia.setLong(6, pedido.getDescuentoCentimos());
            sentencia.setLong(7, pedido.getTotalCentimos());

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se pudo registrar la cabecera del pedido.");
            }
        }

        try (PreparedStatement sentencia =
                     conexion.prepareStatement(
                             "SELECT last_insert_rowid();");
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }

        throw new SQLException(
                "No se pudo recuperar el identificador del pedido.");
    }

    //Actualizacion

    //Cancela un pedido confirmado y devuelve sus productos al inventario dentro de una única transacción.

    public void cancelar(int idPedido) throws SQLException {

        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El identificador debe ser positivo.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                // Comprobar el estado actual del pedido.
                String sqlEstado = """
                        SELECT estado
                        FROM pedido
                        WHERE id_pedido = ?;
                        """;

                String estado;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlEstado)) {

                    sentencia.setInt(1, idPedido);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "No existe el pedido " + idPedido);
                        }

                        estado = resultado.getString("estado");
                    }
                }

                if (!EstadoPedido.CONFIRMADO.name().equals(estado)) {
                    throw new IllegalStateException(
                            "Solo se pueden cancelar pedidos confirmados.");
                }

                // Recuperar los productos y cantidades del pedido.
                String sqlLineas = """
                        SELECT id_producto, cantidad
                        FROM linea_pedido
                        WHERE id_pedido = ?;
                        """;

                List<int[]> lineas = new ArrayList<>();

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlLineas)) {

                    sentencia.setInt(1, idPedido);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        while (resultado.next()) {
                            lineas.add(new int[]{
                                resultado.getInt("id_producto"),
                                resultado.getInt("cantidad")
                            });
                        }
                    }
                }

                if (lineas.isEmpty()) {
                    throw new SQLException(
                            "El pedido no contiene líneas de productos.");
                }

                // Devolver las unidades al inventario.

                for (int[] linea : lineas) {
                    productoDAO.aumentarStock(
                            conexion,
                            linea[0],
                            linea[1]
                    );
                }

                // Cambiar el estado del pedido.
                String sqlCancelar = """
                        UPDATE pedido
                        SET estado = 'CANCELADO'
                        WHERE id_pedido = ?
                          AND estado = 'CONFIRMADO';
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlCancelar)) {

                    sentencia.setInt(1, idPedido);

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo cancelar el pedido.");
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException ex) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }

                throw ex;
            }
        }
    }

    //Avanza el estado de un pedido respetando las transiciones permitidas.
    //CONFIRMADO -> EN_PREPARACION
    //EN_PREPARACION -> ENTREGADO
    //La cancelación debe realizarse mediante cancelar().

    public void cambiarEstado(
            int idPedido,
            EstadoPedido nuevoEstado) throws SQLException {

        if (idPedido <= 0 || nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "Los datos del pedido no son válidos.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                String sqlConsulta = """
                        SELECT estado
                        FROM pedido
                        WHERE id_pedido = ?;
                        """;

                EstadoPedido estadoActual;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlConsulta)) {

                    sentencia.setInt(1, idPedido);

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "No existe el pedido " + idPedido);
                        }

                        estadoActual = EstadoPedido.valueOf(
                                resultado.getString("estado"));
                    }
                }

                boolean permitido
                        = (estadoActual == EstadoPedido.CONFIRMADO
                        && nuevoEstado == EstadoPedido.EN_PREPARACION)
                        || (estadoActual == EstadoPedido.EN_PREPARACION
                        && nuevoEstado == EstadoPedido.ENTREGADO);

                if (!permitido) {
                    throw new IllegalStateException(
                            "No se puede cambiar el pedido de "
                            + estadoActual + " a " + nuevoEstado);
                }

                String sqlActualizar = """
                        UPDATE pedido
                        SET estado = ?
                        WHERE id_pedido = ?
                          AND estado = ?;
                        """;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlActualizar)) {

                    sentencia.setString(1, nuevoEstado.name());
                    sentencia.setInt(2, idPedido);
                    sentencia.setString(3, estadoActual.name());

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el estado del pedido.");
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException ex) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }

                throw ex;
            }
        }
    }
    
    //Obtiene todos los pedidos realizados por un cliente.
    //También recupera las líneas y los datos de cada pedido.

    public List<Pedido> obtenerPorCliente(int idCliente)
            throws SQLException {

        if (idCliente <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del cliente debe ser positivo.");
        }

        //Recuperar los datos del cliente.

        Cliente cliente = new ClienteDAO().buscarPorId(idCliente)
                .orElseThrow(() -> new SQLException(
                        "No se encuentra el cliente con ID " + idCliente));

        String sql = """
                SELECT id_pedido,
                       id_promocion,
                       fecha,
                       estado,
                       subtotal_centimos,
                       descuento_centimos,
                       total_centimos
                FROM pedido
                WHERE id_cliente = ?
                ORDER BY fecha DESC;
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idCliente);

            try (ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {

                    int idPedido = resultado.getInt("id_pedido");

                    //Recuperar la promoción aplicada al pedido.

                    int idPromocion = resultado.getInt("id_promocion");

                    Promocion promocion = null;

                    if (!resultado.wasNull()) {
                        promocion = new PromocionDAO()
                                .buscarPorId(idPromocion)
                                .orElseThrow(() -> new SQLException(
                                        "No se encuentra la promoción con ID "
                                        + idPromocion));
                    }

                    //Recuperar las líneas del pedido.

                    List<LineaPedido> lineas =
                            lineaPedidoDAO.obtenerPorPedido(idPedido);

                    //Reconstruir el pedido.

                    Pedido pedido = new Pedido(
                            idPedido,
                            cliente,
                            promocion,
                            LocalDateTime.parse(
                                    resultado.getString("fecha")),
                            EstadoPedido.valueOf(
                                    resultado.getString("estado")),
                            lineas,
                            resultado.getLong("subtotal_centimos"),
                            resultado.getLong("descuento_centimos"),
                            resultado.getLong("total_centimos")
                    );

                    pedidos.add(pedido);
                }
            }
        }

        return List.copyOf(pedidos);
    }
    
    //Obtiene todos los pedidos registrados en GameStore.
    //También recupera los clientes, promociones y líneas de cada pedido.

    public List<Pedido> obtenerTodos() throws SQLException {

        String sql = """
                SELECT id_pedido,
                       id_cliente,
                       id_promocion,
                       fecha,
                       estado,
                       subtotal_centimos,
                       descuento_centimos,
                       total_centimos
                FROM pedido
                ORDER BY fecha DESC;
                """;

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                int idPedido = resultado.getInt("id_pedido");
                int idCliente = resultado.getInt("id_cliente");

                //Recuperar el cliente asociado al pedido.

                Cliente cliente = new ClienteDAO().buscarPorId(idCliente)
                        .orElseThrow(() -> new SQLException(
                                "No se encuentra el cliente con ID "
                                + idCliente));

                //Recuperar la promoción aplicada al pedido.

                int idPromocion = resultado.getInt("id_promocion");
                boolean promocionNula = resultado.wasNull();

                Promocion promocion = null;

                if (!promocionNula) {
                    promocion = new PromocionDAO()
                            .buscarPorId(idPromocion)
                            .orElseThrow(() -> new SQLException(
                                    "No se encuentra la promoción con ID "
                                    + idPromocion));
                }

                //Recuperar las líneas del pedido.

                List<LineaPedido> lineas =
                        lineaPedidoDAO.obtenerPorPedido(idPedido);

                //Reconstruir el pedido.

                Pedido pedido = new Pedido(
                        idPedido,
                        cliente,
                        promocion,
                        LocalDateTime.parse(
                                resultado.getString("fecha")),
                        EstadoPedido.valueOf(
                                resultado.getString("estado")),
                        lineas,
                        resultado.getLong("subtotal_centimos"),
                        resultado.getLong("descuento_centimos"),
                        resultado.getLong("total_centimos")
                );

                pedidos.add(pedido);
            }
        }

        return List.copyOf(pedidos);
    }
    
    //Obtiene un resumen de las ventas realizadas durante un periodo.
    //No se contabilizan los pedidos cancelados.

    public ResumenVentas obtenerResumenVentas(
            LocalDate fechaInicio,
            LocalDate fechaFin) throws SQLException {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas no pueden ser nulas.");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de fin no puede ser anterior a la de inicio.");
        }

        String sql = """
                SELECT COUNT(*) AS numero_pedidos,
                       COALESCE(SUM(total_centimos), 0)
                           AS facturacion_centimos
                FROM pedido
                WHERE estado <> 'CANCELADO'
                  AND date(fecha) >= date(?)
                  AND date(fecha) <= date(?);
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, fechaInicio.toString());
            sentencia.setString(2, fechaFin.toString());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    int numeroPedidos =
                            resultado.getInt("numero_pedidos");

                    long facturacionCentimos =
                            resultado.getLong("facturacion_centimos");

                    return new ResumenVentas(
                            numeroPedidos,
                            facturacionCentimos);
                }
            }
        }

        throw new SQLException(
                "No se pudo obtener el resumen de ventas.");
    }
}
