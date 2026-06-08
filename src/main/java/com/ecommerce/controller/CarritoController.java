package com.ecommerce.controller;

import com.ecommerce.dao.CarritoDAO;
import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Carrito;
import com.ecommerce.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;

public class CarritoController {

    @FXML
    private TableView<Producto> tablaProductos;

    @FXML
    private TableColumn<Producto, Integer> colProdId;

    @FXML
    private TableColumn<Producto, String> colProdNombre;

    @FXML
    private TableColumn<Producto, Double> colProdPrecio;

    @FXML
    private TableColumn<Producto, String> colProdStock;

    @FXML
    private TableColumn<Producto, String> colProdCategoria;

    @FXML
    private TableColumn<Producto, Void> colProdAccion;

    @FXML
    private TextField searchField;

    @FXML
    private Button buscarButton;

    @FXML
    private TableView<Carrito> tablaCarrito;

    @FXML
    private TableColumn<Carrito, String> colProductoNombre;

    @FXML
    private TableColumn<Carrito, Double> colProductoPrecio;

    @FXML
    private TableColumn<Carrito, Integer> colCantidad;

    @FXML
    private TableColumn<Carrito, Double> colSubtotal;

    @FXML
    private TableColumn<Carrito, Void> colAcciones;

    @FXML
    private Label totalLabel;

    @FXML
    private Button vaciarCarritoButton;

    @FXML
    private Button checkoutButton;

    private CarritoDAO carritoDAO = new CarritoDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private ObservableList<Producto> productoList = FXCollections.observableArrayList();
    private ObservableList<Carrito> carritoList = FXCollections.observableArrayList();

    private int usuarioActualId = 1;

    @FXML
    public void initialize() {
        configurarTablaProductos();
        configurarTablaCarrito();
        cargarProductos();
        cargarCarrito();
    }

    private void configurarTablaProductos() {
        colProdId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProdNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colProdPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colProdPrecio.setCellFactory(tc -> new TableCell<Producto, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });
        colProdStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colProdCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

        colProdAccion.setCellFactory(param -> new TableCell<>() {
            private final Button addButton = new Button("+ Carrito");
            {
                addButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
                addButton.setOnAction(event -> {
                    Producto producto = getTableView().getItems().get(getIndex());
                    agregarAlCarrito(producto);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(addButton);
                }
            }
        });
    }

    private void configurarTablaCarrito() {
        colProductoNombre.setCellValueFactory(new PropertyValueFactory<>("productoNombre"));
        colProductoPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colProductoPrecio.setCellFactory(tc -> new TableCell<Carrito, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setCellFactory(tc -> new TableCell<Carrito, Double>() {
            @Override
            protected void updateItem(Double subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                if (empty || subtotal == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", subtotal));
                }
            }
        });

        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button eliminarButton = new Button("Eliminar");
            {
                eliminarButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 5;");
                eliminarButton.setOnAction(event -> {
                    Carrito item = getTableView().getItems().get(getIndex());
                    eliminarDelCarrito(item);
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
            productoList.setAll(productos);
            tablaProductos.setItems(productoList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarCarrito() {
        try {
            List<Carrito> items = carritoDAO.obtenerCarritoUsuario(usuarioActualId);
            carritoList.setAll(items);
            tablaCarrito.setItems(carritoList);
            actualizarTotal();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void actualizarTotal() {
        double total = carritoList.stream()
                .mapToDouble(Carrito::getSubtotal)
                .sum();
        totalLabel.setText(String.format("$%.2f", total));
    }

    private void agregarAlCarrito(Producto producto) {
        try {
            carritoDAO.agregarAlCarrito(usuarioActualId, producto.getId(), 1);
            cargarCarrito();
            mostrarInfo("Agregado: " + producto.getNombre());
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al agregar producto al carrito");
        }
    }

    private void eliminarDelCarrito(Carrito item) {
        try {
            carritoDAO.eliminarDelCarrito(item.getId());
            cargarCarrito();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void vaciarCarrito() {
        try {
            carritoDAO.vaciarCarrito(usuarioActualId);
            cargarCarrito();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void procederAlPago() {
        if (carritoList.isEmpty()) {
            mostrarError("El carrito está vacío. Agrega productos antes de crear un pedido.");
            return;
        }

        try {
            boolean pedidoCreado = carritoDAO.crearPedidoDesdeCarrito(usuarioActualId);
            if (pedidoCreado) {
                mostrarInfo("Pedido creado exitosamente");
                Stage stage = (Stage) totalLabel.getScene().getWindow();
                stage.close();
            } else {
                mostrarError("Error al crear pedido");
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al crear pedido");
        }
    }

    @FXML
    private void buscarProductos() {
        String termino = searchField.getText();
        if (termino.isEmpty()) {
            cargarProductos();
        } else {
            try {
                List<Producto> productos = productoDAO.buscar(termino);
                productoList.setAll(productos);
                tablaProductos.setItems(productoList);
            } catch (Exception e) {
                e.printStackTrace();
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
