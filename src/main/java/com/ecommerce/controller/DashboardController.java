package com.ecommerce.controller;

import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.dao.PedidoDAO;
import com.ecommerce.dao.UsuarioDAO;
import com.ecommerce.model.Cliente;
import com.ecommerce.model.Usuario;

import java.util.List;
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

public class DashboardController {

    @FXML
    private Label welcomeLabel;
    
    @FXML
    private Label productosCountLabel;
    
    @FXML
    private Label pedidosCountLabel;
    
    @FXML
    private Label clientesCountLabel;
    
    @FXML
    private Label ventasCountLabel;

    @FXML
    private TableView<Cliente> recentClientesTable;

    @FXML
    private TableColumn<Cliente, Integer> colClienteId;

    @FXML
    private TableColumn<Cliente, String> colClienteNombre;

    @FXML
    private TableColumn<Cliente, String> colClienteEmail;

    @FXML
    private TableColumn<Cliente, String> colClienteTelefono;

    private Usuario usuarioActual;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private ObservableList<Cliente> recentClientesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        actualizarEstadisticas();
    }

    @FXML
    public void abrirProductos() {
        abrirVentana("/views/productos.fxml", "Productos");
    }

    @FXML
    public void abrirCarrito() {
        abrirVentana("/views/carrito.fxml", "Carrito");
    }

    @FXML
    public void abrirPedidos() {
        abrirVentana("/views/pedidos.fxml", "Pedidos");
    }

    @FXML
    public void abrirClientes() {
        abrirVentana("/views/clientes.fxml", "Clientes");
    }

    @FXML
    public void abrirReportes() {
        System.out.println("Intentando abrir reportes.fxml");
        abrirVentana("/views/reportes.fxml", "Reportes");
    }

    @FXML
    public void abrirConfiguracion() {
        System.out.println("Intentando abrir configuracion.fxml");
        abrirVentana("/views/configuracion.fxml", "Configuración");
    }

    @FXML
    public void abrirDashboard() {
        abrirVentana("/views/dashboard.fxml", "Dashboard");
    }

    private void abrirVentana(String ruta, String titulo) {
        try {
            System.out.println("Abriendo: " + ruta);

            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource(ruta));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            System.out.println("ERROR AL ABRIR: " + ruta);
            e.printStackTrace();
        }
    }

    @FXML
    public void cerrarSesion() {
        System.out.println("Sesión cerrada");
        // En una aplicación real, podríamos volver a la pantalla de login
        // Por ahora, simplemente cerramos la ventana actual
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.close();
    }

    // Método para ser llamado desde LoginController después de autenticar
    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
        if (usuarioActual != null) {
            welcomeLabel.setText("Bienvenido, " + usuarioActual.getNombre() + "!");
            // Actualizar estadísticas del dashboard
            actualizarEstadisticas();
        } else {
            welcomeLabel.setText("Bienvenido al Dashboard");
        }
    }

    private void configurarTablaClientes() {
        colClienteId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClienteNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colClienteEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colClienteTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
    }

    private void cargarClientesRecientes() {
        try {
            List<Cliente> clientes = usuarioDAO.obtenerClientesPaginado(0, 5);
            recentClientesList.setAll(clientes);
            recentClientesTable.setItems(recentClientesList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void actualizarEstadisticas() {
        try {
            // Configurar tabla de clientes
            configurarTablaClientes();

            // Actualizar contador de productos
            ProductoDAO productoDAO = new ProductoDAO();
            int totalProductos = productoDAO.obtenerTodos().size();
            productosCountLabel.setText(String.valueOf(totalProductos));

            // Actualizar contador de pedidos
            PedidoDAO pedidoDAO = new PedidoDAO();
            int totalPedidos = pedidoDAO.obtenerPedidosUsuario(usuarioActual != null ? usuarioActual.getId() : 1).size();
            pedidosCountLabel.setText(String.valueOf(totalPedidos));

            // Actualizar contador de clientes
            int totalClientes = usuarioDAO.obtenerTodos().size();
            clientesCountLabel.setText(String.valueOf(totalClientes));

            // Actualizar total de ventas
            double totalVentas = pedidoDAO.obtenerTotalVentasUsuario(usuarioActual != null ? usuarioActual.getId() : 1);
            ventasCountLabel.setText(String.format("$%.2f", totalVentas));

            // Cargar clientes recientes en la tabla
            cargarClientesRecientes();
        } catch (Exception e) {
            e.printStackTrace();
            // En caso de error, mantener los valores por defecto
        }
    }
}