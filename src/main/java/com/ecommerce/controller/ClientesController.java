package com.ecommerce.controller;

import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Usuario;
import com.ecommerce.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class ClientesController {

    @FXML
    private TableView<Cliente> tablaClientes;

    @FXML
    private TableColumn<Cliente, Integer> colId;

    @FXML
    private TableColumn<Cliente, String> colNombre;

    @FXML
    private TableColumn<Cliente, String> colEmail;

    @FXML
    private TableColumn<Cliente, String> colTelefono;

    @FXML
    private TableColumn<Cliente, String> colDireccion;

    @FXML
    private TableColumn<Cliente, Void> colAcciones;

    @FXML
    private TextField searchField;

    @FXML
    private Button buscarButton;

    @FXML
    private Button nuevoClienteButton;

    @FXML
    private Button anteriorButton;

    @FXML
    private Button siguienteButton;

    @FXML
    private Label paginaLabel;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ObservableList<Cliente> clientesList = FXCollections.observableArrayList();
    private int paginaActual = 1;
    private final int registrosPorPagina = 10;

    @FXML
    public void initialize() {
        configurarTabla();
        cargarClientes();
        actualizarPaginacion();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        colAcciones.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final Button editarBtn = new Button("Editar");
            private final Button eliminarBtn = new Button("Eliminar");

            {
                editarBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 11px; -fx-background-radius: 3;");
                eliminarBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-background-radius: 3;");

                editarBtn.setOnAction(event -> {
                    Cliente cliente = getTableView().getItems().get(getIndex());
                    modificarCliente(cliente);
                });
                eliminarBtn.setOnAction(event -> {
                    Cliente cliente = getTableView().getItems().get(getIndex());
                    eliminarCliente(cliente);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    javafx.scene.layout.HBox hbox = new javafx.scene.layout.HBox(5);
                    hbox.getChildren().addAll(editarBtn, eliminarBtn);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = usuarioDAO.obtenerClientesPaginado((paginaActual - 1) * registrosPorPagina, registrosPorPagina);
            clientesList.setAll(clientes);
            tablaClientes.setItems(clientesList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void buscarClientes() {
        String filtro = searchField.getText();
        if (filtro.isEmpty()) {
            cargarClientes();
        } else {
            try {
                List<Cliente> clientes = usuarioDAO.buscarClientes(filtro);
                clientesList.setAll(clientes);
                tablaClientes.setItems(clientesList);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void nuevoCliente() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/views/formCliente.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            javafx.stage.Stage stage = (Stage) nuevoClienteButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Crear Nuevo Cliente");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ERROR AL CARGAR FORMULARIO: " + e.getMessage());
        }
    }

    private void modificarCliente(Cliente cliente) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/views/formCliente.fxml"));
            javafx.scene.Parent root = loader.load();

            FormClienteController formController = loader.getController();
            formController.setCliente(cliente);

            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            Stage stage = (Stage) nuevoClienteButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Editar Cliente");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al cargar formulario de edición");
        }
    }

    private void eliminarCliente(Cliente cliente) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar Cliente");
        confirm.setHeaderText("¿Eliminar a " + cliente.getNombre() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                usuarioDAO.eliminarUsuario(cliente.getId());
                cargarClientes();
                actualizarPaginacion();
                mostrarInfo("Cliente eliminado.");
            } catch (Exception e) {
                e.printStackTrace();
                mostrarError("Error al eliminar el cliente");
            }
        }
    }

    @FXML
    private void paginaAnterior() {
        if (paginaActual > 1) {
            paginaActual--;
            cargarClientes();
            actualizarPaginacion();
        }
    }

    @FXML
    private void paginaSiguiente() {
        paginaActual++;
        cargarClientes();
        actualizarPaginacion();
    }

    private void actualizarPaginacion() {
        int totalClientes = usuarioDAO.contarClientes();
        int totalPaginas = (int) Math.ceil((double) totalClientes / registrosPorPagina);
        paginaLabel.setText("Página " + paginaActual + " de " + Math.max(1, totalPaginas));

        anteriorButton.setDisable(paginaActual <= 1);
        siguienteButton.setDisable(paginaActual >= totalPaginas || totalPaginas == 0);
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
