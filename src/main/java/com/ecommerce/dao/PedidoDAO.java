package com.ecommerce.dao;

import com.ecommerce.database.Conexion;
import com.ecommerce.model.DetallePedido;
import com.ecommerce.model.Pedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PedidoDAO {

    private Conexion conexionDB = Conexion.getInstance();

    // OBTENER PEDIDOS DE UN USUARIO
    public List<Pedido> obtenerPedidosUsuario(int usuarioId) {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM pedidos WHERE usuario_id = ? ORDER BY fecha DESC";

        try (Connection conexion = conexionDB.getConnection()) {
            if (conexion == null) return lista;
            try (PreparedStatement statement = conexion.prepareStatement(sql)) {
                statement.setInt(1, usuarioId);
                try (ResultSet resultado = statement.executeQuery()) {
                    while (resultado.next()) {
                        Pedido pedido = new Pedido();
                        pedido.setId(resultado.getInt("id"));
                        pedido.setUsuarioId(resultado.getInt("usuario_id"));
                        pedido.setTotal(resultado.getDouble("total"));
                        pedido.setEstado(resultado.getString("estado"));
                        pedido.setFecha(resultado.getTimestamp("fecha"));
                        lista.add(pedido);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pedidos de usuario:");
            e.printStackTrace();
        }
        return lista;
    }

    // OBTENER DETALLES DE UN PEDIDO
    public List<DetallePedido> obtenerDetallesPedido(int pedidoId) {
        List<DetallePedido> lista = new ArrayList<>();
        String sql = "SELECT dp.*, p.nombre FROM detalle_pedido dp JOIN productos p ON dp.producto_id = p.id WHERE dp.pedido_id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, pedidoId);

            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    DetallePedido detalle = new DetallePedido();
                    detalle.setId(resultado.getInt("id"));
                    detalle.setPedidoId(resultado.getInt("pedido_id"));
                    detalle.setProductoId(resultado.getInt("producto_id"));
                    detalle.setCantidad(resultado.getInt("cantidad"));
                    detalle.setPrecioUnitario(resultado.getDouble("precio_unitario"));
                    detalle.setProductoNombre(resultado.getString("nombre"));
                    lista.add(detalle);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener detalles de pedido:");
            e.printStackTrace();
        }
        return lista;
    }



    // ACTUALIZAR ESTADO DE PEDIDO
    public void actualizarEstado(int pedidoId, String nuevoEstado) {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, nuevoEstado);
            statement.setInt(2, pedidoId);
            statement.executeUpdate();
            System.out.println("Estado del pedido actualizado. Pedido ID: " + pedidoId + ", Nuevo estado: " + nuevoEstado);

        } catch (SQLException e) {
            System.err.println("Error al actualizar estado de pedido:");
            e.printStackTrace();
        }
    }

    // OBTENER PEDIDO POR ID
    public Pedido obtenerPorId(int id) {
        String sql = "SELECT * FROM pedidos WHERE id = ?";
        Pedido pedido = null;

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return null;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    pedido = new Pedido();
                    pedido.setId(resultado.getInt("id"));
                    pedido.setUsuarioId(resultado.getInt("usuario_id"));
                    pedido.setTotal(resultado.getDouble("total"));
                    pedido.setEstado(resultado.getString("estado"));
                    pedido.setFecha(resultado.getTimestamp("fecha"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener pedido por ID:");
            e.printStackTrace();
        }
        return pedido;
    }

    // MÉTODOS PARA REPORTES
    public double obtenerTotalVentasGeneral() {
        double total = 0.0;
        String sql = "SELECT SUM(total) FROM pedidos";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return total;
        try (PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            if (resultado.next()) {
                total = resultado.getDouble(1);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener total de ventas:");
            e.printStackTrace();
        }
        return total;
    }

    public int contarPedidosTotales() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM pedidos";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return count;
        try (PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            if (resultado.next()) {
                count = resultado.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error al contar pedidos:");
            e.printStackTrace();
        }
        return count;
    }

    public List<Object[]> obtenerVentasMensuales() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT TO_CHAR(fecha, 'YYYY-MM') as mes, SUM(total) as total " +
                     "FROM pedidos " +
                     "WHERE fecha >= CURRENT_DATE - INTERVAL '12 months' " +
                     "GROUP BY TO_CHAR(fecha, 'YYYY-MM') " +
                     "ORDER BY mes";

        try (Connection conexion = conexionDB.getConnection()) {
            if (conexion == null) return lista;
            try (PreparedStatement statement = conexion.prepareStatement(sql);
                 ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {
                    String mes = resultado.getString("mes");
                    double total = resultado.getDouble("total");
                    lista.add(new Object[]{mes, total});
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas mensuales:");
            e.printStackTrace();
        }
        return lista;
    }

    // MÉTODOS PARA PEDIDOS DE USUARIO ESPECÍFICO
    public double obtenerTotalVentasUsuario(int usuarioId) {
        double total = 0.0;
        String sql = "SELECT SUM(total) FROM pedidos WHERE usuario_id = ?";

        try (Connection conexion = conexionDB.getConnection()) {
            if (conexion == null) return total;
            try (PreparedStatement statement = conexion.prepareStatement(sql)) {
                statement.setInt(1, usuarioId);
                try (ResultSet resultado = statement.executeQuery()) {
                    if (resultado.next()) {
                        total = resultado.getDouble(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener total de ventas por usuario:");
            e.printStackTrace();
        }
        return total;
    }

    public int contarPedidosPendientesUsuario(int usuarioId) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM pedidos WHERE usuario_id = ? AND estado = 'PENDIENTE'";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return count;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);
            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    count = resultado.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al contar pedidos pendientes por usuario:");
            e.printStackTrace();
        }
        return count;
    }

    // GUARDAR NUEVO PEDIDO
    public void guardarPedido(Pedido pedido) throws SQLException {
        String sql = "INSERT INTO pedidos(usuario_id, total, estado, fecha) VALUES(?, ?, ?, ?)";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) throw new SQLException("No hay conexión a la base de datos");
        try (PreparedStatement statement = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, pedido.getUsuarioId());
            statement.setDouble(2, pedido.getTotal());
            statement.setString(3, pedido.getEstado());
            statement.setTimestamp(4, new java.sql.Timestamp(pedido.getFecha().getTime()));

            int filasAfectadas = statement.executeUpdate();
            if (filasAfectadas > 0) {
                try (ResultSet rs = statement.getGeneratedKeys()) {
                    if (rs.next()) {
                        pedido.setId(rs.getInt(1));
                    }
                }
                System.out.println("Pedido guardado exitosamente para usuario ID: " + pedido.getUsuarioId() + ", Pedido ID: " + pedido.getId());
            } else {
                throw new SQLException("No se guardó ningún pedido");
            }
        }
    }
    
    // GUARDAR DETALLE DE PEDIDO
    public void guardarDetallePedido(DetallePedido detalle) {
        String sql = "INSERT INTO detalle_pedido(pedido_id, producto_id, cantidad, precio_unitario) VALUES(?, ?, ?, ?)";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, detalle.getPedidoId());
            statement.setInt(2, detalle.getProductoId());
            statement.setInt(3, detalle.getCantidad());
            statement.setDouble(4, detalle.getPrecioUnitario());

            int filasAfectadas = statement.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Detalle de pedido guardado exitosamente para pedido ID: " + detalle.getPedidoId());
            } else {
                System.out.println("Advertencia: No se guardó ningún detalle de pedido");
            }

        } catch (SQLException e) {
            System.err.println("ERROR AL GUARDAR DETALLE DE PEDIDO: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // OBTENER TOP 5 PRODUCTOS MAS VENDIDOS
    public List<Object[]> obtenerTopProductos(int limite) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.nombre, SUM(dp.cantidad) as total_vendido " +
                     "FROM detalle_pedido dp " +
                     "JOIN productos p ON p.id = dp.producto_id " +
                     "GROUP BY p.id, p.nombre " +
                     "ORDER BY total_vendido DESC LIMIT ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {
            statement.setInt(1, limite);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{rs.getString("nombre"), rs.getInt("total_vendido")});
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener top productos:");
            e.printStackTrace();
        }
        return lista;
    }

    // ELIMINAR PEDIDO (con sus detalles)
    public void eliminarPedido(int pedidoId) {
        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try {
            conexion.setAutoCommit(false);

            try (PreparedStatement deleteDetalles = conexion.prepareStatement("DELETE FROM detalle_pedido WHERE pedido_id = ?")) {
                deleteDetalles.setInt(1, pedidoId);
                deleteDetalles.executeUpdate();
            }

            try (PreparedStatement deletePedido = conexion.prepareStatement("DELETE FROM pedidos WHERE id = ?")) {
                deletePedido.setInt(1, pedidoId);
                deletePedido.executeUpdate();
            }

            conexion.commit();
            System.out.println("Pedido eliminado. Pedido ID: " + pedidoId);
        } catch (SQLException e) {
            System.err.println("Error al eliminar pedido:");
            e.printStackTrace();
            try {
                conexion.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}