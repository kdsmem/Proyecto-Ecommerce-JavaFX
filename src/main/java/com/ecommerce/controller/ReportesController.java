package com.ecommerce.controller;

import com.ecommerce.dao.PedidoDAO;
import com.ecommerce.model.Pedido;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;

public class ReportesController {

    @FXML
    private PieChart ventasMensualChart;

    @FXML
    private Label totalVentasLabel;

    @FXML
    private Label totalPedidosLabel;

    @FXML
    private Label promedioTicketLabel;

    @FXML
    private VBox topProductosBox;

    @FXML
    private Button actualizarButton;

    private PedidoDAO pedidoDAO = new PedidoDAO();
    private Timeline autoRefresh;

    @FXML
    public void initialize() {
        cargarReportes();
        iniciarAutoRefresh();
    }

    private void iniciarAutoRefresh() {
        autoRefresh = new Timeline(
            new KeyFrame(Duration.seconds(10), event -> actualizarReportes())
        );
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();
    }

    private void cargarReportes() {
        try {
            double totalVentas = pedidoDAO.obtenerTotalVentasGeneral();
            int totalPedidos = pedidoDAO.contarPedidosTotales();
            double promedioTicket = totalPedidos > 0 ? totalVentas / totalPedidos : 0;

            totalVentasLabel.setText(String.format("$%.2f", totalVentas));
            totalPedidosLabel.setText(String.valueOf(totalPedidos));
            promedioTicketLabel.setText(String.format("$%.2f", promedioTicket));

            cargarGraficoVentasMensuales();
            cargarTopProductos();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargarGraficoVentasMensuales() {
        try {
            List<Object[]> ventasMensuales = pedidoDAO.obtenerVentasMensuales();

            ventasMensualChart.setTitle("Ventas Mensuales (Últimos 12 meses)");
            ventasMensualChart.getData().clear();

            for (Object[] dato : ventasMensuales) {
                String mes = (String) dato[0];
                double monto = ((Number) dato[1]).doubleValue();
                PieChart.Data slice = new PieChart.Data(mes + ": $" + String.format("%.2f", monto), monto);
                ventasMensualChart.getData().add(slice);
            }
        } catch (Exception e) {
            e.printStackTrace();
            ventasMensualChart.setTitle("Error al cargar datos");
        }
    }

    private void cargarTopProductos() {
        try {
            List<Object[]> topProductos = pedidoDAO.obtenerTopProductos(5);
            topProductosBox.getChildren().clear();

            for (int i = 0; i < topProductos.size(); i++) {
                Object[] producto = topProductos.get(i);
                String nombre = (String) producto[0];
                int cantidad = ((Number) producto[1]).intValue();

                Label nombreLabel = new Label((i + 1) + ". " + nombre);
                nombreLabel.setStyle("-fx-font-size: 14px;");

                Label cantidadLabel = new Label(cantidad + " unidades");
                cantidadLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

                HBox hbox = new HBox();
                hbox.setSpacing(5);
                hbox.getChildren().addAll(nombreLabel, cantidadLabel);
                topProductosBox.getChildren().add(hbox);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void actualizarReportes() {
        ventasMensualChart.getData().clear();
        cargarReportes();
    }
}
