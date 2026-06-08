package com.ecommerce.controller;

import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Usuario;
import com.ecommerce.controller.DashboardClienteController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    // Campos del formulario de registro
    @FXML
    private TextField nombreField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField confirmPasswordField;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    public void handleLogin() {

        String email = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validación
        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Complete todos los campos");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Autenticación mediante DAO
        try {
            Usuario usuario = usuarioDAO.autenticar(email, password);
            if (usuario != null) {
                // Login exitoso - redirigir según el rol
                try {
                    String vista;
                    String titulo;
                    boolean esAdmin = usuario.getRol() == null || !"CLIENTE".equalsIgnoreCase(usuario.getRol());
                    if (esAdmin) {
                        vista = "/views/dashboard.fxml";
                        titulo = "Dashboard Admin - " + usuario.getNombre();
                    } else {
                        vista = "/views/dashboardCliente.fxml";
                        titulo = "Dashboard Cliente - " + usuario.getNombre();
                    }

                    System.out.println("Rol: " + usuario.getRol() + ", esAdmin: " + esAdmin + ", cargando: " + vista);

                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource(vista)
                    );
                    Parent root = loader.load();

                    // Pasar el usuario autenticado al dashboard
                    if (esAdmin) {
                        DashboardController dashboardController = loader.getController();
                        dashboardController.setUsuarioActual(usuario);
                    } else {
                        DashboardClienteController dashboardController = loader.getController();
                        dashboardController.setUsuarioActual(usuario);
                    }

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle(titulo);
                    stage.show();

                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Error al abrir dashboard");
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            } else {
                statusLabel.setText("Usuario o contraseña incorrectos");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error de autenticación");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    // Método para manejar el registro (si se añade en el futuro)
    @FXML
    public void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/registro.fxml") // Asumiendo que existe
            );
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Registro de Usuario");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error al abrir registro");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void handleRegisterSubmit() {
        // Obtener valores del formulario
        String nombre = nombreField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validación
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            statusLabel.setText("Complete todos los campos");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        if (!password.equals(confirmPassword)) {
            statusLabel.setText("Las contraseñas no coinciden");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Validar formato de email básico
        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setText("Ingrese un email válido");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Intentar registrar el usuario
        try {
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre(nombre);
            nuevoUsuario.setEmail(email);
            nuevoUsuario.setPassword(password);
            // Por defecto, nuevo usuario es CLIENTE
            nuevoUsuario.setRol("CLIENTE");

            // Guardar en base de datos
            usuarioDAO.registrarUsuario(nuevoUsuario);

            statusLabel.setText("Registro exitoso. Ahora puede iniciar sesión");
            statusLabel.setStyle("-fx-text-fill: green;");

            // Limpiar formulario después de un breve retraso
            // En una app real, podríamos redirigir automáticamente al login
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error al registrar usuario: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/login.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Iniciar Sesión");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error al volver al login");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
}