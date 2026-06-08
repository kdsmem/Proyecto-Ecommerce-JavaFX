package com.ecommerce.controller;

import com.ecommerce.dao.PedidoDAO;
import com.ecommerce.model.Pedido;
import com.ecommerce.model.DetallePedido;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class PedidoController {

    @FXML
    private TableView<Pedido> tablaPedidos;

    @FXML
    private TableColumn<Pedido, Integer> colPedidoId;

    @FXML
    private TableColumn<Pedido, String> colFecha;

    @FXML
    private TableColumn<Pedido, String> colTotal;

    @FXML
    private TableColumn<Pedido, String> colEstado;

    @FXML
    private TableColumn<Pedido, Void> colAcciones;

    @FXML
    private Label totalVentasLabel;

    @FXML
    private Label pendientesLabel;

    @FXML
    private Button actualizarButton;

    @FXML
    private Button nuevoPedidoButton;

    @FXML
    private Button detallesButton;

    private PedidoDAO pedidoDAO = new PedidoDAO();
    private ObservableList<Pedido> pedidoList = FXCollections.observableArrayList();

    private int usuarioActualId = 1;

    @FXML
    public void initialize() {
        configurarTabla();
        cargarPedidos();
        actualizarEstadisticas();
    }

    private void configurarTabla() {
        colPedidoId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFormateada"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalFormateado"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colAcciones.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final Button detallesBtn = new Button("Ver");
            private final Button estadoBtn = new Button("Estado");
            private final Button eliminarBtn = new Button("Eliminar");

            {
                detallesBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 11px; -fx-background-radius: 3;");
                estadoBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 11px; -fx-background-radius: 3;");
                eliminarBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px; -fx-background-radius: 3;");

                detallesBtn.setOnAction(event -> {
                    Pedido pedido = getTableView().getItems().get(getIndex());
                    verDetallesPedido(pedido);
                });
                estadoBtn.setOnAction(event -> {
                    Pedido pedido = getTableView().getItems().get(getIndex());
                    cambiarEstadoPedido(pedido);
                });
                eliminarBtn.setOnAction(event -> {
                    Pedido pedido = getTableView().getItems().get(getIndex());
                    eliminarPedido(pedido);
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
                    hbox.getChildren().addAll(detallesBtn, estadoBtn, eliminarBtn);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void cargarPedidos() {
        try {
            List<Pedido> pedidos = pedidoDAO.obtenerPedidosUsuario(usuarioActualId);
            pedidoList.setAll(pedidos);
            tablaPedidos.setItems(pedidoList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void actualizarEstadisticas() {
        try {
            double totalVentas = pedidoDAO.obtenerTotalVentasUsuario(usuarioActualId);
            int pendientes = pedidoDAO.contarPedidosPendientesUsuario(usuarioActualId);
            totalVentasLabel.setText(String.format("$%.2f", totalVentas));
            pendientesLabel.setText(String.valueOf(pendientes));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void actualizarLista() {
        cargarPedidos();
        actualizarEstadisticas();
    }

    @FXML
    private void crearNuevoPedido() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/views/formPedido.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            Stage stage = (Stage) nuevoPedidoButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Crear Nuevo Pedido");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ERROR AL CARGAR FORMULARIO DE PEDIDO: " + e.getMessage());
        }
    }

    @FXML
    private void verDetallesPedido() {
        Pedido pedidoSeleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (pedidoSeleccionado != null) {
            verDetallesPedido(pedidoSeleccionado);
        }
    }

    private void verDetallesPedido(Pedido pedido) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Pedido #").append(pedido.getId()).append("\n\n");
            List<DetallePedido> detalles = pedidoDAO.obtenerDetallesPedido(pedido.getId());
            for (DetallePedido detalle : detalles) {
                sb.append(detalle.getProductoNombre())
                  .append(" x").append(detalle.getCantidad())
                  .append("  $").append(String.format("%.2f", detalle.getPrecioUnitario()))
                  .append("  = $").append(String.format("%.2f", detalle.getSubtotal()))
                  .append("\n");
            }
            sb.append("\nTotal: $").append(String.format("%.2f", pedido.getTotal()));
            sb.append("\nEstado: ").append(pedido.getEstado());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Detalles del Pedido #" + pedido.getId());
            alert.setHeaderText(null);
            alert.setContentText(sb.toString());
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarEstadoPedido(Pedido pedido) {
        List<String> opciones = Arrays.asList("pendiente", "enviado", "entregado", "cancelado");
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pedido.getEstado(), opciones);
        dialog.setTitle("Cambiar Estado");
        dialog.setHeaderText("Pedido #" + pedido.getId());
        dialog.setContentText("Selecciona el nuevo estado:");

        Optional<String> resultado = dialog.showAndWait();
        resultado.ifPresent(nuevoEstado -> {
            try {
                pedidoDAO.actualizarEstado(pedido.getId(), nuevoEstado);
                cargarPedidos();
                actualizarEstadisticas();
                mostrarInfo("Estado del pedido #" + pedido.getId() + " actualizado a: " + nuevoEstado);
            } catch (Exception e) {
                e.printStackTrace();
                mostrarError("Error al cambiar estado del pedido");
            }
        });
    }

    private void eliminarPedido(Pedido pedido) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar Pedido");
        confirm.setHeaderText("¿Eliminar pedido #" + pedido.getId() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                pedidoDAO.eliminarPedido(pedido.getId());
                cargarPedidos();
                actualizarEstadisticas();
                mostrarInfo("Pedido #" + pedido.getId() + " eliminado.");
            } catch (Exception e) {
                e.printStackTrace();
                mostrarError("Error al eliminar el pedido");
            }
        }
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
