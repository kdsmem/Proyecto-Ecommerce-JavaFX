package com.ecommerce.controller;

import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Usuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;

public class ConfiguracionController {

    @FXML
    private TextField nombreField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private CheckBox notificacionesEmailCheck;

    @FXML
    private CheckBox notificacionesPushCheck;

    @FXML
    private CheckBox actualizacionesAutoCheck;

    @FXML
    private ComboBox<String> temaComboBox;

    @FXML
    private Slider fuenteSlider;

    @FXML
    private Button guardarButton;

    @FXML
    private Button eliminarButton;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("ADMINISTRADOR", "CLIENTE");
        roleComboBox.setValue("CLIENTE");

        temaComboBox.getItems().addAll("Claro", "Oscuro", "Azul");
        temaComboBox.setValue("Claro");

        Label statusLabel = new Label();
        statusLabel.setVisible(false);
    }

    @FXML
    private void guardarUsuario() {
        String nombre = nombreField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String rol = roleComboBox.getValue();

        if (nombre.isEmpty() || email.isEmpty()) {
            mostrarAlerta("Error", "Nombre y correo son obligatorios", Alert.AlertType.ERROR);
            return;
        }

        if (!password.isEmpty() && !password.equals(confirmPassword)) {
            mostrarAlerta("Error", "Las contraseñas no coinciden", Alert.AlertType.ERROR);
            return;
        }

        try {
            Usuario usuario = usuarioDAO.autenticar(email, password.isEmpty() ? "dummy" : password);
            if (usuario != null) {
                usuario.setNombre(nombre);
                usuario.setEmail(email);
                usuario.setRol(rol);
                if (!password.isEmpty()) {
                    usuario.setPassword(password);
                }
                usuarioDAO.actualizar(usuario);
                mostrarAlerta("Éxito", "Usuario actualizado correctamente", Alert.AlertType.INFORMATION);
            } else {
                Usuario nuevoUsuario = new Usuario();
                nuevoUsuario.setNombre(nombre);
                nuevoUsuario.setEmail(email);
                nuevoUsuario.setPassword(password.isEmpty() ? "123456" : password);
                nuevoUsuario.setRol(rol);
                usuarioDAO.registrarUsuario(nuevoUsuario);
                mostrarAlerta("Éxito", "Nuevo usuario creado correctamente", Alert.AlertType.INFORMATION);
            }
            limpiarCampos();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al guardar usuario: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void eliminarUsuario() {
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            mostrarAlerta("Error", "Ingrese el correo del usuario a eliminar", Alert.AlertType.ERROR);
            return;
        }

        try {
            java.util.List<Usuario> usuarios = usuarioDAO.obtenerTodos();
            for (Usuario u : usuarios) {
                if (u.getEmail().equals(email)) {
                    usuarioDAO.eliminarUsuario(u.getId());
                    limpiarCampos();
                    mostrarAlerta("Éxito", "Usuario eliminado correctamente", Alert.AlertType.INFORMATION);
                    return;
                }
            }
            mostrarAlerta("Error", "No se encontró usuario con ese correo", Alert.AlertType.ERROR);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Error al eliminar usuario", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void limpiarCampos() {
        nombreField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        roleComboBox.setValue("CLIENTE");
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
