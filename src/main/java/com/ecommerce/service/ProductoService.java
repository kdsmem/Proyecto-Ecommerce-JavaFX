package com.ecommerce.service;

import com.ecommerce.dao.ProductoDAO;
import com.ecommerce.model.Producto;

import java.util.List;

public class ProductoService {
     
    private ProductoDAO productoDAO = new ProductoDAO();
     
    public ProductoService() {
        this.productoDAO = new ProductoDAO();
    }
     
    public void guardarProducto(Producto producto) {
        productoDAO.guardar(producto);
    }
    public void crearProducto(Producto producto) {
        productoDAO.guardar(producto);
    }
     
    public List<Producto> listarProductos() {
        return productoDAO.obtenerTodos();
    }
     
    public void editarProducto(Producto producto) {
        productoDAO.actualizar(producto);
    }
     
    public void eliminarProducto(Producto producto) {
        productoDAO.eliminar(producto.getId());
    }
     
    public Producto buscarProducto(int productoId) {
        return productoDAO.obtenerPorId(productoId);
    }
     
    public void actualizarStock(int productoId, int cantidad) {
        productoDAO.actualizarStock(productoId, cantidad);
    }
}