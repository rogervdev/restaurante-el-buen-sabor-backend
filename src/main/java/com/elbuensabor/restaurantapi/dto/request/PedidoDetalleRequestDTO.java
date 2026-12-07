package com.elbuensabor.restaurantapi.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDetalleRequestDTO {

    private Long platoId;                  // Para MENÚ (puede ser null en CARTA)
    private Long catalogoPlatoCartaId;     // Para CARTA (puede ser null en MENÚ)
    private Long presaId;                  // Cambio de presa (opcional)
    private Long entradaId;                // Entrada del menú (opcional, solo MENÚ)
    private Long bebidaId;                 // Bebida del menú (opcional)

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor o igual a 1")
    private Integer cantidad;

    // ✅ AGREGADO: Para que el deserializador de Jackson no rechace la petición
    private Double precioUnitario;

    private String observacion;
}