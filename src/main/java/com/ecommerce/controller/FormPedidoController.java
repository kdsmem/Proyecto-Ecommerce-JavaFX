package com.ecommerce.controller;

import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Producto;
import com.ecommerce.model.Carrito;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.animation.PauseTransition;
import javafx.util.Callback;
import javafx.util.Duration;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javafx.stage.Stage;

public class FormPedidoController {

    @FXML
    private Label clienteLabel;
    
    @FXML
    private Label fechaLabel;
    
    @FXML
    private TextField productoSearchField;
    
    @FXML
    private Button buscarProductoButton;
    
    @FXML
    private TableView<Producto> productosTable;
    
    @FXML
    private TableColumn<Producto, String> colProductoNombre;
    
    @FXML
    private TableColumn<Producto, Double> colProductoPrecio;
    
    @FXML
    private TableColumn<Producto, Integer> colProductoStock;
    
    @FXML
    private TableColumn<Producto, Void> colProductoAccion;
    
    @FXML
    private TableView<Carrito> detallesTable;
    
    @FXML
    private TableColumn<Carrito, String> colDetalleProducto;
    
    @FXML
    private TableColumn<Carrito, Integer> colDetalleCantidad;
    
    @FXML
    private TableColumn<Carrito, Double> colDetallePrecio;
    
    @FXML
    private TableColumn<Carrito, Double> colDetalleSubtotal;
    
    @FXML
    private TableColumn<Carrito, Void> colDetalleAccion;
    
    @FXML
    private Label subtotalLabel;
    
    @FXML
    private Label impuestosLabel;
    
    @FXML
    private Label totalLabel;
    
    @FXML
    private Button crearPedidoButton;
    
    @FXML
    private Button cancelarButton;
    
    private ProductoDAO productoDAO = new ProductoDAO();
    private ObservableList<Producto> productosList = FXCollections.observableArrayList();
    private ObservableList<Carrito> detallesList = FXCollections.observableArrayList();
    
    // Usuario actual (en una aplicación real vendría del login)
    private int usuarioActualId = 1; // Para testing, en producción vendría de sesión

    @FXML
    public void initialize() {
        // Configurar fecha actual
        fechaLabel.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        
        // Configurar cliente (en una app real vendría del login)
        clienteLabel.setText("Cliente Actual (ID: " + usuarioActualId + ")");
        
        // Configurar tablas
        configurarTablaProductos();
        configurarTablaDetalles();
        
        // Cargar productos disponibles
        cargarProductos();
    }
    
    private void configurarTablaProductos() {
        colProductoNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colProductoPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colProductoStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        
        // Configurar columna de acción (botón agregar)
        colProductoAccion.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final Button agregarButton = new Button("Agregar");
            
            {
                agregarButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                agregarButton.setOnAction(event -> {
                    Producto producto = getTableView().getItems().get(getIndex());
                    agregarProductoAlPedido(producto);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(agregarButton);
                }
            }
        });
    }
    
    private void configurarTablaDetalles() {
        colDetalleProducto.setCellValueFactory(new PropertyValueFactory<>("productoNombre"));
        colDetalleCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colDetallePrecio.setCellValueFactory(new PropertyValueFactory<>("productoPrecio"));
        colDetalleSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        
        // Configurar columna de acción (botón eliminar)
        colDetalleAccion.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final Button eliminarButton = new Button("Eliminar");
            
            {
                eliminarButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                eliminarButton.setOnAction(event -> {
                    Carrito item = getTableView().getItems().get(getIndex());
                    eliminarItemDelPedido(item);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(eliminarButton);
                }
            }
        });
    }
    
    private void cargarProductos() {
        try {
            List<Producto> productos = productoDAO.obtenerTodos();
            productosList.setAll(productos);
            productosTable.setItems(productosList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void buscarProductos() {
        String termino = productoSearchField.getText().trim();
        if (termino.isEmpty()) {
            cargarProductos();
        } else {
            try {
                List<Producto> productos = productoDAO.buscar(termino);
                productosList.setAll(productos);
                productosTable.setItems(productosList);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private void agregarProductoAlPedido(Producto producto) {
        // Verificar si el producto ya está en el carrito
        for (Carrito item : detallesList) {
            if (item.getProductoId() == producto.getId()) {
                // Incrementar cantidad
                item.setCantidad(item.getCantidad() + 1);
                actualizarTotales();
                return;
            }
        }
        
        // Agregar nuevo item al carrito
        Carrito nuevoItem = new Carrito();
        nuevoItem.setProductoId(producto.getId());
        nuevoItem.setProductoNombre(producto.getNombre());
        nuevoItem.setProductoPrecio(producto.getPrecio());
        nuevoItem.setCantidad(1);
        
        detallesList.add(nuevoItem);
        actualizarTotales();
    }
    
    private void eliminarItemDelPedido(Carrito item) {
        detallesList.remove(item);
        actualizarTotales();
    }
    
    private void actualizarTotales() {
        double subtotal = 0.0;
        for (Carrito item : detallesList) {
            subtotal += item.getSubtotal();
        }
        
        double impuestos = subtotal * 0.16; // 16% de impuestos
        double total = subtotal + impuestos;
        
        subtotalLabel.setText(String.format("$%.2f", subtotal));
        impuestosLabel.setText(String.format("$%.2f", impuestos));
        totalLabel.setText(String.format("$%.2f", total));
        
        // Actualizar la tabla
        detallesTable.setItems(detallesList);
        detallesTable.refresh();
    }
    
    @FXML
    private void handleCrearPedido() {
        if (detallesList.isEmpty()) {
            mostrarError("Debe agregar al menos un producto al pedido");
            return;
        }
        
        try {
            // Crear el pedido principal
            com.ecommerce.model.Pedido nuevoPedido = new com.ecommerce.model.Pedido();
            nuevoPedido.setUsuarioId(usuarioActualId);
            nuevoPedido.setTotal(Double.parseDouble(totalLabel.getText().replace("$", "")));
            nuevoPedido.setEstado("PENDIENTE");
            nuevoPedido.setFecha(new Timestamp(new java.util.Date().getTime()));
            
            // Guardar el pedido y obtener su ID
            com.ecommerce.dao.PedidoDAO pedidoDAO = new com.ecommerce.dao.PedidoDAO();
            pedidoDAO.guardarPedido(nuevoPedido);
            
            // Guardar los detalles del pedido
            for (Carrito item : detallesList) {
                com.ecommerce.model.DetallePedido detalle = new com.ecommerce.model.DetallePedido();
                detalle.setPedidoId(nuevoPedido.getId()); // Este ID se asigna al guardar
                detalle.setProductoId(item.getProductoId());
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecioUnitario(item.getProductoPrecio());
                
                pedidoDAO.guardarDetallePedido(detalle);
            }
            
            // Mostrar éxito y volver a la lista de pedidos
            mostrarExito("Pedido creado exitosamente con ID: " + nuevoPedido.getId());
            
            // Después de un breve retraso, volver a la lista de pedidos
            javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
            delay.setOnFinished(event -> {
                try {
                    volverAPedidos();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            delay.play();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al crear el pedido: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancelar() {
        try {
            volverAPedidos();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void volverAPedidos() throws Exception {
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
            getClass().getResource("/views/pedidos.fxml"));
        javafx.scene.Parent root = loader.load();
        
        javafx.scene.Scene scene = new javafx.scene.Scene(root);
        javafx.stage.Stage stage = (Stage) clienteLabel.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Historial de Pedidos");
    }
    
    private void mostrarError(String mensaje) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private void mostrarExito(String mensaje) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}