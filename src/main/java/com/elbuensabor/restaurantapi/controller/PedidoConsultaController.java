package com.elbuensabor.restaurantapi.controller;

import com.elbuensabor.restaurantapi.dto.response.PedidoResponseDTO;
import com.elbuensabor.restaurantapi.service.PedidoConsultaService;
import com.elbuensabor.restaurantapi.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoConsultaController {

    private final PedidoConsultaService pedidoConsultaService;
    private final PedidoService pedidoService;

    @GetMapping("/hoy")
    public ResponseEntity<List<PedidoResponseDTO>> obtenerPedidosDelDia() {
        return ResponseEntity.ok(pedidoConsultaService.obtenerPedidosDelDia());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> obtenerPedidoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPedidoPorId(id));
    }
}