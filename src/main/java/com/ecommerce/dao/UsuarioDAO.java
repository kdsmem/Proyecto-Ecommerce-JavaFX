package com.ecommerce.dao;

import com.ecommerce.database.Conexion;
import com.ecommerce.model.Usuario;
import com.ecommerce.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private Conexion conexionDB = Conexion.getInstance();

    // REGISTRAR USUARIO
    public void registrarUsuario(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre, email, password, rol, telefono, direccion) VALUES(?, ?, ?, ?, ?, ?)";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) throw new SQLException("No hay conexión a la base de datos");
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, usuario.getNombre());
            statement.setString(2, usuario.getEmail());
            statement.setString(3, usuario.getPassword());
            statement.setString(4, usuario.getRol());

            String telefono = "";
            String direccion = "";
            if (usuario instanceof Cliente) {
                Cliente cliente = (Cliente) usuario;
                telefono = cliente.getTelefono() != null ? cliente.getTelefono() : "";
                direccion = cliente.getDireccion() != null ? cliente.getDireccion() : "";
            }
            statement.setString(5, telefono);
            statement.setString(6, direccion);

            statement.executeUpdate();
            System.out.println("Usuario registrado: " + usuario.getEmail());
        }
    }

    // AUTENTICAR USUARIO - RETORNA EL OBJETO USUARIO O NULL
    public Usuario autenticar(String email, String password) {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND password = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return null;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(resultado.getInt("id"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setEmail(resultado.getString("email"));
                    usuario.setPassword(resultado.getString("password"));
                    usuario.setRol(resultado.getString("rol"));
                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en autenticación:");
            e.printStackTrace();
        }
        return null;
    }

    // OBTENER USUARIO POR ID
    public Usuario obtenerPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return null;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultado = statement.executeQuery()) {
                if (resultado.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setId(resultado.getInt("id"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setEmail(resultado.getString("email"));
                    usuario.setPassword(resultado.getString("password"));
                    usuario.setRol(resultado.getString("rol"));
                    return usuario;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener usuario por ID:");
            e.printStackTrace();
        }
        return null;
    }

    // ACTUALIZAR USUARIO
    public void actualizarUsuario(Usuario usuario) {
        String sql = "UPDATE usuarios SET nombre = ?, email = ?, password = ?, rol = ?, telefono = ?, direccion = ? WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, usuario.getNombre());
            statement.setString(2, usuario.getEmail());
            statement.setString(3, usuario.getPassword());
            statement.setString(4, usuario.getRol());
            String telefono = "";
            String direccion = "";
            if (usuario instanceof Cliente) {
                Cliente c = (Cliente) usuario;
                telefono = c.getTelefono() != null ? c.getTelefono() : "";
                direccion = c.getDireccion() != null ? c.getDireccion() : "";
            }
            statement.setString(5, telefono);
            statement.setString(6, direccion);
            statement.setInt(7, usuario.getId());

            statement.executeUpdate();
            System.out.println("Usuario actualizado: " + usuario.getEmail());

        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario:");
            e.printStackTrace();
        }
    }

    // ACTUALIZAR CLIENTE (incluye telefono/direccion)
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE usuarios SET nombre = ?, email = ?, password = ?, rol = ?, telefono = ?, direccion = ? WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setString(1, cliente.getNombre());
            statement.setString(2, cliente.getEmail());
            statement.setString(3, cliente.getPassword());
            statement.setString(4, cliente.getRol());
            statement.setString(5, cliente.getTelefono() != null ? cliente.getTelefono() : "");
            statement.setString(6, cliente.getDireccion() != null ? cliente.getDireccion() : "");
            statement.setInt(7, cliente.getId());

            statement.executeUpdate();
            System.out.println("Cliente actualizado: " + cliente.getEmail());

        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente:");
            e.printStackTrace();
        }
    }

    // ELIMINAR USUARIO
    public void eliminarUsuario(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
            System.out.println("Usuario eliminado con ID: " + id);

        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario:");
            e.printStackTrace();
        }
    }

    // OBTENER TODOS LOS USUARIOS
    public List<Usuario> obtenerTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY nombre";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            while (resultado.next()) {
                Usuario usuario = new Usuario();
                usuario.setId(resultado.getInt("id"));
                usuario.setNombre(resultado.getString("nombre"));
                usuario.setEmail(resultado.getString("email"));
                usuario.setPassword(resultado.getString("password"));
                usuario.setRol(resultado.getString("rol"));
                lista.add(usuario);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener usuarios:");
            e.printStackTrace();
        }
        return lista;
    }

    // ACTUALIZAR USUARIO (método alternativo)
    public void actualizar(Usuario usuario) {
        actualizarUsuario(usuario);
    }

    // OBTENER CLIENTES PAGINADO
    public List<Cliente> obtenerClientesPaginado(int offset, int limite) {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE rol = 'CLIENTE' ORDER BY nombre LIMIT ? OFFSET ?";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            statement.setInt(1, limite);
            statement.setInt(2, offset);

            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setId(resultado.getInt("id"));
                    cliente.setNombre(resultado.getString("nombre"));
                    cliente.setEmail(resultado.getString("email"));
                    cliente.setTelefono(resultado.getString("telefono"));
                    cliente.setDireccion(resultado.getString("direccion"));
                    lista.add(cliente);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener clientes paginado:");
            e.printStackTrace();
        }
        return lista;
    }

    // BUSCAR CLIENTES
    public List<Cliente> buscarClientes(String termino) {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE rol = 'CLIENTE' AND (nombre LIKE ? OR email LIKE ?) ORDER BY nombre";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return lista;
        try (PreparedStatement statement = conexion.prepareStatement(sql)) {

            String likeTerm = "%" + termino + "%";
            statement.setString(1, likeTerm);
            statement.setString(2, likeTerm);

            try (ResultSet resultado = statement.executeQuery()) {
                while (resultado.next()) {
                    Cliente cliente = new Cliente();
                    cliente.setId(resultado.getInt("id"));
                    cliente.setNombre(resultado.getString("nombre"));
                    cliente.setEmail(resultado.getString("email"));
                    cliente.setTelefono(resultado.getString("telefono"));
                    cliente.setDireccion(resultado.getString("direccion"));
                    lista.add(cliente);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar clientes:");
            e.printStackTrace();
        }
        return lista;
    }

    // CONTAR CLIENTES
    public int contarClientes() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM usuarios WHERE rol = 'CLIENTE'";

        Connection conexion = conexionDB.getConnection();
        if (conexion == null) return count;
        try (PreparedStatement statement = conexion.prepareStatement(sql);
             ResultSet resultado = statement.executeQuery()) {

            if (resultado.next()) {
                count = resultado.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("Error al contar clientes:");
            e.printStackTrace();
        }
        return count;
    }
}