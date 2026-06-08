package com.ecommerce.controller;

import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

public class ProductoController {

    @FXML
    private TableView<Producto> tablaProductos;
    
    @FXML
    private TableColumn<Producto, Integer> colId;
    
    @FXML
    private TableColumn<Producto, String> colNombre;
    
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    
    @FXML
    private TableColumn<Producto, String> colStock;
    
    @FXML
    private TableColumn<Producto, String> colCategoria;
    
    @FXML
    private TextField nombreField;
    
    @FXML
    private TextField precioField;
    
    @FXML
    private TextField stockField;
    
    @FXML
    private TextField categoriaField;
    
    @FXML
    private TextField searchField;
    
    @FXML
    private Button buscarButton;
    
    @FXML
    private Button guardarButton;
    
    @FXML
    private Button eliminarButton;
    
    @FXML
    private Button limpiarButton;
    
    private ProductoDAO productoDAO = new ProductoDAO();
    private ObservableList<Producto> productoList = FXCollections.observableArrayList();
    private Producto productoSeleccionado;
    
    @FXML
    public void initialize() {
        configurarTabla();
        cargarProductos();
        configurarSeleccionTabla();
    }
    
    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setCellFactory(tc -> new TableCell<Producto, Double>() {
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
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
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
    
    private void configurarSeleccionTabla() {
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSeleccion, nuevaSeleccion) -> {
            if (nuevaSeleccion != null) {
                productoSeleccionado = nuevaSeleccion;
                mostrarProductoSeleccionado();
            }
        });
    }
    
    private void mostrarProductoSeleccionado() {
        if (productoSeleccionado != null) {
            nombreField.setText(productoSeleccionado.getNombre());
            precioField.setText(String.valueOf(productoSeleccionado.getPrecio()));
            stockField.setText(String.valueOf(productoSeleccionado.getStock()));
            categoriaField.setText(productoSeleccionado.getCategoria());
        }
    }
    
    @FXML
    private void guardarProducto() {
        if (productoSeleccionado != null) {
            // Actualizar producto existente
            productoSeleccionado.setNombre(nombreField.getText());
            try {
                productoSeleccionado.setPrecio(Double.parseDouble(precioField.getText()));
                productoSeleccionado.setStock(Integer.parseInt(stockField.getText()));
                productoSeleccionado.setCategoria(categoriaField.getText());
                
                productoDAO.actualizar(productoSeleccionado);
                cargarProductos(); // Refrescar la tabla
                limpiarCampos();
                mostrarInfo("Producto actualizado: " + productoSeleccionado.getNombre());
            } catch (NumberFormatException e) {
                mostrarError("Precio y stock deben ser números válidos");
            } catch (Exception e) {
                e.printStackTrace();
                mostrarError("Error al actualizar producto");
            }
        } else {
            // Crear nuevo producto
            try {
                Producto nuevoProducto = new Producto();
                nuevoProducto.setNombre(nombreField.getText());
                nuevoProducto.setPrecio(Double.parseDouble(precioField.getText()));
                nuevoProducto.setStock(Integer.parseInt(stockField.getText()));
                nuevoProducto.setCategoria(categoriaField.getText());
                
                productoDAO.guardar(nuevoProducto);
                cargarProductos(); // Refrescar la tabla
                limpiarCampos();
                mostrarInfo("Producto creado: " + nuevoProducto.getNombre());
            } catch (NumberFormatException e) {
                mostrarError("Precio y stock deben ser números válidos");
            } catch (Exception e) {
                e.printStackTrace();
                mostrarError("Error al crear producto");
            }
        }
    }
    
    @FXML
    private void eliminarProducto() {
        if (productoSeleccionado != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar eliminación");
            alert.setHeaderText("¿Estás seguro de que deseas eliminar este producto?");
            alert.setContentText("Producto: " + productoSeleccionado.getNombre());
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try {
                    productoDAO.eliminar(productoSeleccionado.getId());
                    cargarProductos(); // Refrescar la tabla
                    limpiarCampos();
                    mostrarInfo("Producto eliminado: " + productoSeleccionado.getNombre());
                } catch (Exception e) {
                    e.printStackTrace();
                    mostrarError("Error al eliminar producto");
                }
            }
        } else {
            mostrarError("Selecciona un producto para eliminar");
        }
    }
    
    @FXML
    private void limpiarCampos() {
        nombreField.clear();
        precioField.clear();
        stockField.clear();
        categoriaField.clear();
        tablaProductos.getSelectionModel().clearSelection();
        productoSeleccionado = null;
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
                mostrarError("Error al buscar productos");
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