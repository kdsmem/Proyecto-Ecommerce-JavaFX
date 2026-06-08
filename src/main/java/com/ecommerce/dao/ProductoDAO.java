package com.ecommerce.dao;

import com.ecommerce.database.Conexion;
import com.ecommerce.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private Conexion conexionDB = Conexion.getInstance();

    // GUARDAR PRODUCTO
    public void guardar(Producto producto) {
        String sql = "INSERT INTO productos(nombre, precio, stock, categoria) VALUES(?, ?, ?, ?)";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, producto.getNombre());
            statement.setDouble(2, producto.getPrecio());
            statement.setInt(3, producto.getStock());
            statement.setString(4, producto.getCategoria());

            statement.executeUpdate();
            System.out.println("Producto guardado: " + producto.getNombre());

        } catch (SQLException e) {
            System.err.println("Error al guardar producto:");
            e.printStackTrace();
        }
    }

    // OBTENER TODOS LOS PRODUCTOS
    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos ORDER BY nombre";

        try (Connection conexion = conexionDB.getConnection()) {
            if (conexion == null) return lista;
            try (PreparedStatement statement = conexion.prepareStatement(sql);
                 ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    Producto producto = new Producto();
                    producto.setId(resultado.getInt("id"));
                    producto.setNombre(resultado.getString("nombre"));
                    producto.setPrecio(resultado.getDouble("precio"));
                    producto.setStock(resultado.getInt("stock"));
                    producto.setCategoria(resultado.getString("categoria"));
                    lista.add(producto);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener productos:");
            e.printStackTrace();
        }
        return lista;
    }

    // OBTENER PRODUCTO POR ID
    public Producto obtenerPorId(int id) {
        String sql = "SELECT * FROM productos WHERE id = ?";
        Producto producto = null;

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return null;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    producto = new Producto();
                    producto.setId(resultado.getInt("id"));
                    producto.setNombre(resultado.getString("nombre"));
                    producto.setPrecio(resultado.getDouble("precio"));
                    producto.setStock(resultado.getInt("stock"));
                    producto.setCategoria(resultado.getString("categoria"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener producto por ID:");
            e.printStackTrace();
        }
        return producto;
    }

    // ACTUALIZAR PRODUCTO
    public void actualizar(Producto producto) {
        String sql = "UPDATE productos SET nombre = ?, precio = ?, stock = ?, categoria = ? WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, producto.getNombre());
            statement.setDouble(2, producto.getPrecio());
            statement.setInt(3, producto.getStock());
            statement.setString(4, producto.getCategoria());
            statement.setInt(5, producto.getId());

            statement.executeUpdate();
            System.out.println("Producto actualizado: " + producto.getNombre());

        } catch (SQLException e) {
            System.err.println("Error al actualizar producto:");
            e.printStackTrace();
        }
    }

    // ELIMINAR PRODUCTO
    public void eliminar(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
            System.out.println("Producto eliminado con ID: " + id);

        } catch (SQLException e) {
            System.err.println("Error al eliminar producto:");
            e.printStackTrace();
        }
    }

    // ACTUALIZAR STOCK (usado al procesar pedidos)
    public void actualizarStock(int productoId, int nuevaCantidad) {
        String sql = "UPDATE productos SET stock = ? WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, nuevaCantidad);
            statement.setInt(2, productoId);
            statement.executeUpdate();
            System.out.println("Stock actualizado para producto ID: " + productoId + " a: " + nuevaCantidad);

        } catch (SQLException e) {
            System.err.println("Error al actualizar stock:");
            e.printStackTrace();
        }
    }

    // BUSCAR PRODUCTOS POR NOMBRE O CATEGORÍA
    public List<Producto> buscar(String termino) {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR categoria LIKE ? ORDER BY nombre";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            String likeTerm = "%" + termino + "%";
            statement.setString(1, likeTerm);
            statement.setString(2, likeTerm);

            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    Producto producto = new Producto();
                    producto.setId(resultado.getInt("id"));
                    producto.setNombre(resultado.getString("nombre"));
                    producto.setPrecio(resultado.getDouble("precio"));
                    producto.setStock(resultado.getInt("stock"));
                    producto.setCategoria(resultado.getString("categoria"));
                    lista.add(producto);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar productos:");
            e.printStackTrace();
        }
        return lista;
    }
}