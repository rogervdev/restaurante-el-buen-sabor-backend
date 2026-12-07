package com.elbuensabor.restaurantapi.mapper;

import com.elbuensabor.restaurantapi.dto.response.DashboardResumenResponseDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class DashboardMapper {

    public DashboardResumenResponseDTO toResumen(
            LocalDate fecha,
            Double ventasTotales,
            int totalPedidos,
            Map<String, Long> pedidosPorEstado,
            List<DashboardResumenResponseDTO.PlatoMasVendidoDTO> platosMasVendidos,
            List<DashboardResumenResponseDTO.AlertaStockDTO> alertasStock) {

        Map<String, Long> estados = pedidosPorEstado != null ? pedidosPorEstado : Map.of();

        return DashboardResumenResponseDTO.builder()
                .fecha(fecha)
                .ventasTotales(ventasTotales)
                .totalPedidos(totalPedidos)
                .pedidosPendientes(estados.getOrDefault("PENDIENTE", 0L).intValue())
                .pedidosEnCocina(estados.getOrDefault("EN_COCINA", 0L).intValue())
                .pedidosListos(estados.getOrDefault("LISTO", 0L).intValue())
                .pedidosEntregados(estados.getOrDefault("ENTREGADO", 0L).intValue())
                .platosMasVendidos(platosMasVendidos != null ? platosMasVendidos : List.of())
                .alertasStockBajo(alertasStock != null ? alertasStock : List.of())
                .build();
    }

    public DashboardResumenResponseDTO.PlatoMasVendidoDTO toPlatoMasVendido(
            String nombrePlato,
            Integer cantidadVendida,
            Double ingresosGenerados) {

        return DashboardResumenResponseDTO.PlatoMasVendidoDTO.builder()
                .nombrePlato(nombrePlato)
                .cantidadVendida(cantidadVendida)
                .ingresosGenerados(ingresosGenerados)
                .build();
    }

    public DashboardResumenResponseDTO.AlertaStockDTO toAlertaStock(
            String nombreProducto,
            String tipo,
            Integer stockActual) {

        return DashboardResumenResponseDTO.AlertaStockDTO.builder()
                .nombreProducto(nombreProducto)
                .tipo(tipo)
                .stockActual(stockActual)
                .build();
    }
}
