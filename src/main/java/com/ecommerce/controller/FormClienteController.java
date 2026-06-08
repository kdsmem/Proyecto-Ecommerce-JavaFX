package com.ecommerce.controller;

import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Cliente;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.util.Duration;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormClienteController {

    @FXML
    private TextField nombreField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField telefonoField;

    @FXML
    private TextField direccionField;

    @FXML
    private Button crearButton;

    @FXML
    private Label statusLabel;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Cliente clienteEditando = null;

    @FXML
    public void initialize() {
    }

    public void setCliente(Cliente cliente) {
        this.clienteEditando = cliente;
        nombreField.setText(cliente.getNombre());
        emailField.setText(cliente.getEmail());
        passwordField.setText(cliente.getPassword());
        telefonoField.setText(cliente.getTelefono());
        direccionField.setText(cliente.getDireccion());
        crearButton.setText("Guardar Cambios");
    }

    @FXML
    private void handleCrearCliente() {
        statusLabel.setText("");

        String nombre = nombreField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String telefono = telefonoField.getText().trim();
        String direccion = direccionField.getText().trim();

        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Complete todos los campos requeridos");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showError("Ingrese un correo electrónico válido");
            return;
        }

        try {
            if (clienteEditando != null) {
                clienteEditando.setNombre(nombre);
                clienteEditando.setEmail(email);
                clienteEditando.setPassword(password);
                clienteEditando.setTelefono(telefono);
                clienteEditando.setDireccion(direccion);
                usuarioDAO.actualizar(clienteEditando);
                showSuccess("Cliente actualizado exitosamente.");
            } else {
                Cliente cliente = new Cliente();
                cliente.setNombre(nombre);
                cliente.setEmail(email);
                cliente.setPassword(password);
                cliente.setRol("CLIENTE");
                cliente.setTelefono(telefono);
                cliente.setDireccion(direccion);
                usuarioDAO.registrarUsuario(cliente);
                showSuccess("Cliente creado exitosamente.");
            }

            PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
            delay.setOnFinished(event -> volverALista());
            delay.play();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleVolver() {
        volverALista();
    }

    private void volverALista() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/clientes.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) nombreField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestión de Clientes");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error al volver a la lista");
        }
    }

    private void showError(String message) {
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        statusLabel.setText(message);
    }

    private void showSuccess(String message) {
        statusLabel.setStyle("-fx-text-fill: #27ae60;");
        statusLabel.setText(message);
    }
}
