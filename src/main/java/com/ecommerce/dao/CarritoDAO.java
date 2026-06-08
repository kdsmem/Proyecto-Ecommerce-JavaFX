package com.ecommerce.dao;

import com.ecommerce.database.Conexion;
import com.ecommerce.model.Carrito;
import com.ecommerce.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CarritoDAO {

    private Conexion conexionDB = Conexion.getInstance();
    private ProductoDAO productoDAO = new ProductoDAO();

    // AGREGAR AL CARRITO
    public void agregarAlCarrito(int usuarioId, int productoId, int cantidad) {
        // Primero verificar si el producto ya está en el carrito
        Carrito existente = obtenerCarritoItem(usuarioId, productoId);
        
        String sql;
        if (existente != null) {
            // Actualizar cantidad
            sql = "UPDATE carrito SET cantidad = cantidad + ? WHERE usuario_id = ? AND producto_id = ?";
        } else {
            // Insertar nuevo item
            sql = "INSERT INTO carrito(usuario_id, producto_id, cantidad) VALUES(?, ?, ?)";
        }

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            if (existente != null) {
                statement.setInt(1, cantidad);
                statement.setInt(2, usuarioId);
                statement.setInt(3, productoId);
            } else {
                statement.setInt(1, usuarioId);
                statement.setInt(2, productoId);
                statement.setInt(3, cantidad);
            }

            statement.executeUpdate();
            System.out.println("Producto agregado al carrito. Usuario: " + usuarioId + ", Producto: " + productoId + ", Cantidad: " + cantidad);

        } catch (SQLException e) {
            System.err.println("Error al agregar al carrito:");
            e.printStackTrace();
        }
    }

    // OBTENER ITEM DEL CARRITO
    private Carrito obtenerCarritoItem(int usuarioId, int productoId) {
        String sql = "SELECT c.*, p.nombre, p.precio FROM carrito c JOIN productos p ON c.producto_id = p.id WHERE c.usuario_id = ? AND c.producto_id = ?";
        Carrito carrito = null;

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);
            statement.setInt(2, productoId);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    carrito = new Carrito();
                    carrito.setId(resultado.getInt("id"));
                    carrito.setUsuarioId(resultado.getInt("usuario_id"));
                    carrito.setProductoId(resultado.getInt("producto_id"));
                    carrito.setCantidad(resultado.getInt("cantidad"));
                    carrito.setProductoNombre(resultado.getString("nombre"));
                    carrito.setProductoPrecio(resultado.getDouble("precio"));
                    carrito.setSubtotal(resultado.getInt("cantidad") * resultado.getDouble("precio"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener item del carrito:");
            e.printStackTrace();
        }
        return carrito;
    }

    // OBTENER CARRITO COMPLETO DE UN USUARIO
    public List<Carrito> obtenerCarritoUsuario(int usuarioId) {
        List<Carrito> lista = new ArrayList<>();
        String sql = "SELECT c.*, p.nombre, p.precio FROM carrito c JOIN productos p ON c.producto_id = p.id WHERE c.usuario_id = ?";

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);

            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    Carrito carrito = new Carrito();
                    carrito.setId(resultado.getInt("id"));
                    carrito.setUsuarioId(resultado.getInt("usuario_id"));
                    carrito.setProductoId(resultado.getInt("producto_id"));
                    carrito.setCantidad(resultado.getInt("cantidad"));
                    carrito.setProductoNombre(resultado.getString("nombre"));
                    carrito.setProductoPrecio(resultado.getDouble("precio"));
                    carrito.setSubtotal(resultado.getInt("cantidad") * resultado.getDouble("precio"));
                    lista.add(carrito);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener carrito de usuario:");
            e.printStackTrace();
        }
        return lista;
    }

    // ELIMINAR ITEM DEL CARRITO
    public void eliminarDelCarrito(int carritoId) {
        String sql = "DELETE FROM carrito WHERE id = ?";

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, carritoId);
            statement.executeUpdate();
            System.out.println("Item eliminado del carrito con ID: " + carritoId);

        } catch (SQLException e) {
            System.err.println("Error al eliminar del carrito:");
            e.printStackTrace();
        }
    }

    // VACIAR CARRITO DE UN USUARIO
    public void vaciarCarrito(int usuarioId) {
        String sql = "DELETE FROM carrito WHERE usuario_id = ?";

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);
            statement.executeUpdate();
            System.out.println("Carrito vaciado para usuario ID: " + usuarioId);

        } catch (SQLException e) {
            System.err.println("Error al vaciar carrito:");
            e.printStackTrace();
        }
    }

    // CREAR PEDIDO DESDE EL CARRITO
    public boolean crearPedidoDesdeCarrito(int usuarioId) {
        Connection conexion = null;
        try {
            conexion = conexionDB.getConnection();
            if (conexion == null) {
                System.err.println("Error: No hay conexión a la base de datos");
                return false;
            }
            conexion.setAutoCommit(false);

            // 1. Obtener items del carrito (consulta directa, sin cerrar conexión)
            List<Carrito> carritoItems = new ArrayList<>();
            String selectSql = "SELECT c.*, p.nombre, p.precio FROM carrito c JOIN productos p ON c.producto_id = p.id WHERE c.usuario_id = ?";
            try (PreparedStatement selectStmt = conexion.prepareStatement(selectSql)) {
                selectStmt.setInt(1, usuarioId);
                try (ResultSet resultado = selectStmt.executeQuery()) {
                    while (resultado.next()) {
                        Carrito item = new Carrito();
                        item.setId(resultado.getInt("id"));
                        item.setUsuarioId(resultado.getInt("usuario_id"));
                        item.setProductoId(resultado.getInt("producto_id"));
                        item.setCantidad(resultado.getInt("cantidad"));
                        item.setProductoNombre(resultado.getString("nombre"));
                        item.setProductoPrecio(resultado.getDouble("precio"));
                        item.setSubtotal(resultado.getInt("cantidad") * resultado.getDouble("precio"));
                        carritoItems.add(item);
                    }
                }
            }

            if (carritoItems.isEmpty()) {
                conexion.rollback();
                return false;
            }

            // 2. Calcular total
            double total = carritoItems.stream()
                    .mapToDouble(Carrito::getSubtotal)
                    .sum();

            // 3. Crear pedido
            String pedidoSql = "INSERT INTO pedidos(usuario_id, total, estado) VALUES(?, ?, 'pendiente')";
            int pedidoId;
            try (PreparedStatement pedidoStmt = conexion.prepareStatement(pedidoSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                pedidoStmt.setInt(1, usuarioId);
                pedidoStmt.setDouble(2, total);
                pedidoStmt.executeUpdate();
                try (ResultSet generatedKeys = pedidoStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pedidoId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("No se pudo obtener el ID del pedido");
                    }
                }
            }

            // 4. Crear detalles del pedido y actualizar stock
            String detalleSql = "INSERT INTO detalle_pedido(pedido_id, producto_id, cantidad, precio_unitario) VALUES(?, ?, ?, ?)";
            String updateStockSql = "UPDATE productos SET stock = stock - ? WHERE id = ?";

            try (PreparedStatement detalleStmt = conexion.prepareStatement(detalleSql);
                 PreparedStatement updateStmt = conexion.prepareStatement(updateStockSql)) {

                for (Carrito item : carritoItems) {
                    detalleStmt.setInt(1, pedidoId);
                    detalleStmt.setInt(2, item.getProductoId());
                    detalleStmt.setInt(3, item.getCantidad());
                    detalleStmt.setDouble(4, item.getProductoPrecio());
                    detalleStmt.addBatch();

                    updateStmt.setInt(1, item.getCantidad());
                    updateStmt.setInt(2, item.getProductoId());
                    updateStmt.addBatch();
                }

                detalleStmt.executeBatch();
                updateStmt.executeBatch();
            }

            // 5. Vaciar carrito (consulta directa, sin cerrar conexión)
            try (PreparedStatement deleteStmt = conexion.prepareStatement("DELETE FROM carrito WHERE usuario_id = ?")) {
                deleteStmt.setInt(1, usuarioId);
                deleteStmt.executeUpdate();
            }

            // 6. Confirmar transacción
            conexion.commit();
            System.out.println("Pedido creado exitosamente. Pedido ID: " + pedidoId + ", Usuario: " + usuarioId);
            return true;

        } catch (SQLException e) {
            System.err.println("Error al crear pedido desde carrito:");
            e.printStackTrace();
            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conexion != null) {
                try {
                    conexion.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // OBTENER TOTAL DE VENTAS DE UN USUARIO
    public double obtenerTotalVentasUsuario(int usuarioId) {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM pedidos WHERE usuario_id = ?";
        double total = 0;

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    total = resultado.getDouble(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener total de ventas:");
            e.printStackTrace();
        }
        return total;
    }

    // CONTAR PEDIDOS PENDIENTES DE UN USUARIO
    public int contarPedidosPendientesUsuario(int usuarioId) {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE usuario_id = ? AND estado = 'pendiente'";
        int count = 0;

        try (Connection conexion = conexionDB.getConnection();
             PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, usuarioId);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    count = resultado.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al contar pedidos pendientes:");
            e.printStackTrace();
        }
        return count;
    }
}