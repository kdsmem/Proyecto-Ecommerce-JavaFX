package com.ecommerce.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int id;
    private int usuarioId;
    private Timestamp fecha;
    private double total;
    private String estado;

    private List<DetallePedido> items;

    // Constructor vacío
    public Pedido() {
        items = new ArrayList<>();
    }

    // Constructor completo
    public Pedido(int id, int usuarioId, Timestamp fecha, double total, String estado) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
        this.items = new ArrayList<>();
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

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List<DetallePedido> getItems() {
        return items;
    }

    public void setItems(List<DetallePedido> items) {
        this.items = items;
    }

    // Métodos de conveniencia para la UI
    public String getFechaFormateada() {
        if (fecha == null) return "";
        return new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(fecha);
    }

    public String getTotalFormateado() {
        return String.format("$%.2f", total);
    }
}