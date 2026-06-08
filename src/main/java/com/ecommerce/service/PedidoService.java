package com.ecommerce.service;

import com.ecommerce.dao.PedidoDAO;
import com.ecommerce.model.DetallePedido;
import com.ecommerce.model.Pedido;

import java.util.List;

public class PedidoService {
    private PedidoDAO pedidoDAO;
     
    public PedidoService() {
        this.pedidoDAO = new PedidoDAO();
    }
     
    // Obtener pedidos de un usuario
    public List<Pedido> obtenerPedidosUsuario(int usuarioId) {
        return pedidoDAO.obtenerPedidosUsuario(usuarioId);
    }
     
    // Obtener detalles de un pedido
    public List<DetallePedido> obtenerDetallesPedido(int pedidoId) {
        return pedidoDAO.obtenerDetallesPedido(pedidoId);
    }
     
    // Obtener total de ventas de un usuario
    public double obtenerTotalVentasUsuario(int usuarioId) {
        return pedidoDAO.obtenerTotalVentasUsuario(usuarioId);
    }
     
    // Contar pedidos pendientes de un usuario
    public int contarPedidosPendientesUsuario(int usuarioId) {
        return pedidoDAO.contarPedidosPendientesUsuario(usuarioId);
    }
     
    // Actualizar estado de pedido
    public void actualizarEstado(int pedidoId, String nuevoEstado) {
        pedidoDAO.actualizarEstado(pedidoId, nuevoEstado);
    }
     
    // Obtener pedido por ID
    public Pedido obtenerPedidoPorId(int id) {
        return pedidoDAO.obtenerPorId(id);
    }
     
    // Método para crear un pedido (llamar desde CarritoDAO)
    public boolean crearPedido(Pedido pedido) {
        // Esta implementación sería más compleja, pero por ahora delegamos a CarritoDAO
        // En una arquitectura mejorada, este servicio coordinaría entre varios DAOs
        return false; // Placeholder
    }
}