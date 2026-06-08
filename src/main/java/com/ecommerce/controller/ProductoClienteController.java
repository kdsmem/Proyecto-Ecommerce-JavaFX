package com.ecommerce.controller;

import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Producto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ProductoClienteController {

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
    private TextField searchField;

    private ProductoDAO productoDAO = new ProductoDAO();
    private ObservableList<Producto> productoList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarProductos();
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
}
