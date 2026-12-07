package com.elbuensabor.restaurantapi.mapper;

import com.elbuensabor.restaurantapi.dto.response.RucResponseDTO;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RucMapper {

    public RucResponseDTO toResponseDTO(Map<String, Object> response, String rucFallback) {
        if (response == null) {
            return null;
        }

        return RucResponseDTO.builder()
                .ruc(asString(response.get("numero_documento"), rucFallback))
                .razonSocial(asString(response.get("razon_social"), ""))
                .direccion(asString(response.get("direccion"), ""))
                .estado(asString(response.get("estado"), ""))
                .build();
    }

    private String asString(Object value, String fallback) {
        return value != null ? String.valueOf(value) : fallback;
    }
}
