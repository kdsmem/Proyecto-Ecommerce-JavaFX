package com.ecommerce.service;

import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Usuario;

public class UsuarioService {

    private UsuarioDAO usuarioDAO =
            new UsuarioDAO();

    // REGISTRAR USUARIO
    public void registrarUsuario(
            Usuario usuario) {

        try {
            usuarioDAO.registrarUsuario(usuario);
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    // LOGIN
    public Usuario login(
            String email,
            String password) {

        return usuarioDAO.autenticar(email, password);
    }

    // VALIDAR EMAIL
    public boolean validarEmail(
            String email) {

        return email.contains("@");
    }

    // VALIDAR PASSWORD
    public boolean validarPassword(
            String password) {

        return password.length() >= 6;
    }

    // INICIAR SESION
    public boolean iniciarSesion(
            String email,
            String password) {

        return login(email, password) != null;
    }
}