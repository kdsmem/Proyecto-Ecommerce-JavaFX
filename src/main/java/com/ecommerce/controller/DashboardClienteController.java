package com.ecommerce.controller;

import com.ecommerce.dao.PedidoDAO;
import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Pedido;
import com.ecommerce.model.Usuario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;

public class DashboardClienteController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label productosCountLabel;

    @FXML
    private Label pedidosCountLabel;

    @FXML
    private Label ventasCountLabel;

    @FXML
    private TableView<Pedido> recentPedidosTable;

    @FXML
    private TableColumn<Pedido, Integer> colPedidoId;

    @FXML
    private TableColumn<Pedido, String> colPedidoFecha;

    @FXML
    private TableColumn<Pedido, String> colPedidoTotal;

    @FXML
    private TableColumn<Pedido, String> colPedidoEstado;

    private Usuario usuarioActual;
    private ProductoDAO productoDAO = new ProductoDAO();
    private PedidoDAO pedidoDAO = new PedidoDAO();
    private ObservableList<Pedido> recentPedidosList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTablaPedidos();
    }

    @FXML
    public void abrirProductos() {
        abrirVentana("/views/productosCliente.fxml", "Productos");
    }

    @FXML
    public void abrirCarrito() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/carrito.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Carrito");
            stage.setScene(new Scene(root));
            stage.setOnHiding(event -> actualizarEstadisticas());
            stage.show();
        } catch (Exception e) {
            System.err.println("Error al abrir carrito:");
            e.printStackTrace();
        }
    }

    @FXML
    public void abrirPedidos() {
        abrirVentana("/views/pedidos.fxml", "Mis Pedidos");
    }

    @FXML
    public void abrirDashboard() {
        abrirVentana("/views/dashboardCliente.fxml", "Dashboard");
    }

    private void abrirVentana(String ruta, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            System.err.println("Error al abrir ventana: " + ruta);
            e.printStackTrace();
        }
    }

    @FXML
    public void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Iniciar Sesión");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        if (usuarioActual != null && welcomeLabel != null) {
            welcomeLabel.setText("Bienvenido, " + usuarioActual.getNombre() + "!");
            actualizarEstadisticas();
        } else if (welcomeLabel != null) {
            welcomeLabel.setText("Bienvenido");
        }
    }

    private void configurarTablaPedidos() {
        if (colPedidoId == null || colPedidoFecha == null ||
            colPedidoTotal == null || colPedidoEstado == null) {
            return;
        }
        colPedidoId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPedidoFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFormateada"));
        colPedidoTotal.setCellValueFactory(new PropertyValueFactory<>("totalFormateado"));
        colPedidoEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
    }

    private void cargarPedidosRecientes() {
        try {
            if (usuarioActual == null || recentPedidosTable == null) return;
            List<Pedido> pedidos = pedidoDAO.obtenerPedidosUsuario(usuarioActual.getId());
            if (!pedidos.isEmpty()) {
                int count = Math.min(pedidos.size(), 5);
                recentPedidosList.setAll(pedidos.subList(0, count));
            } else {
                recentPedidosList.clear();
            }
            recentPedidosTable.setItems(recentPedidosList);
        } catch (Exception e) {
            System.err.println("Error al cargar pedidos recientes:");
            e.printStackTrace();
        }
    }

    private void actualizarEstadisticas() {
        try {
            if (usuarioActual == null) return;
            configurarTablaPedidos();

            int totalProductos = productoDAO.obtenerTodos().size();
            if (productosCountLabel != null) {
                productosCountLabel.setText(String.valueOf(totalProductos));
            }

            List<Pedido> pedidos = pedidoDAO.obtenerPedidosUsuario(usuarioActual.getId());
            if (pedidosCountLabel != null) {
                pedidosCountLabel.setText(String.valueOf(pedidos.size()));
            }

            double totalVentas = pedidoDAO.obtenerTotalVentasUsuario(usuarioActual.getId());
            if (ventasCountLabel != null) {
                ventasCountLabel.setText(String.format("$%.2f", totalVentas));
            }

            cargarPedidosRecientes();
        } catch (Exception e) {
            System.err.println("Error al actualizar estadísticas:");
            e.printStackTrace();
        }
    }
}
