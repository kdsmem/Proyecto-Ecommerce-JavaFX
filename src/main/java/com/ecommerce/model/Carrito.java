package com.ecommerce.model;

public class Carrito {

    private int id;
    private int usuarioId;
    private int productoId;
    private int cantidad;
    private String productoNombre;
    private double productoPrecio;
    private double subtotal;

    // Constructor vacío
    public Carrito() {
    }

    // Constructor completo
    public Carrito(int id, int usuarioId, int productoId, int cantidad,
                   String productoNombre, double productoPrecio) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.productoNombre = productoNombre;
        this.productoPrecio = productoPrecio;
        this.subtotal = cantidad * productoPrecio;
    }

    // GETTERS Y SETTERS

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        this.subtotal = cantidad * productoPrecio;
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public double getPrecio() {
        return productoPrecio;
    }

    public double getProductoPrecio() {
        return productoPrecio;
    }

    public void setProductoPrecio(double productoPrecio) {
        this.productoPrecio = productoPrecio;
        this.subtotal = cantidad * productoPrecio;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}