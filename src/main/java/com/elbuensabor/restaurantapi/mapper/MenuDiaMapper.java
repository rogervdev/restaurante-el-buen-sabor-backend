package com.elbuensabor.restaurantapi.mapper;

import com.elbuensabor.restaurantapi.dto.request.ConfigurarMenuDiaRequestDTO;
import com.elbuensabor.restaurantapi.dto.response.MenuDiaConfiguradoResponseDTO;
import com.elbuensabor.restaurantapi.dto.response.PlatoMenuResponseDTO;
import com.elbuensabor.restaurantapi.dto.response.PresaResponseDTO;
import com.elbuensabor.restaurantapi.model.CatalogoPlatoMenu;
import com.elbuensabor.restaurantapi.model.PlatoMenuDia;
import com.elbuensabor.restaurantapi.model.Presa;
import com.elbuensabor.restaurantapi.model.PresaDia;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class MenuDiaMapper {

    public PlatoMenuDia toEntity(
            ConfigurarMenuDiaRequestDTO.PlatoDiaItemDTO item,
            CatalogoPlatoMenu plato,
            LocalDate fecha) {

        if (item == null || plato == null) {
            return null;
        }

        int stock = item.getStock() != null ? item.getStock() : 0;
        return PlatoMenuDia.builder()
                .catalogoPlatoMenu(plato)
                .fecha(fecha)
                .stock(stock)
                .disponible(stock > 0)
                .build();
    }

    public PresaDia toEntity(
            ConfigurarMenuDiaRequestDTO.PresaDiaItemDTO item,
            Presa presa,
            LocalDate fecha) {

        if (item == null || presa == null) {
            return null;
        }

        return PresaDia.builder()
                .presa(presa)
                .fecha(fecha)
                .stock(item.getStock() != null ? item.getStock() : 0)
                .build();
    }

    public MenuDiaConfiguradoResponseDTO toConfiguradoResponseDTO(
            LocalDate fecha,
            List<PlatoMenuResponseDTO> platos,
            List<PresaResponseDTO> presas) {

        List<PlatoMenuResponseDTO> platosSeguros = platos != null ? platos : List.of();
        List<PresaResponseDTO> presasSeguras = presas != null ? presas : List.of();

        return MenuDiaConfiguradoResponseDTO.builder()
                .fecha(fecha)
                .totalPlatos(platosSeguros.size())
                .totalPresas(presasSeguras.size())
                .platos(platosSeguros)
                .presas(presasSeguras)
                .build();
    }
}
