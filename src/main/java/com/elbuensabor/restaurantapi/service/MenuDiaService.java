package com.elbuensabor.restaurantapi.service;

import com.elbuensabor.restaurantapi.dto.request.ConfigurarMenuDiaRequestDTO;
import com.elbuensabor.restaurantapi.dto.response.MenuDiaConfiguradoResponseDTO;
import com.elbuensabor.restaurantapi.dto.response.PlatoMenuResponseDTO;
import com.elbuensabor.restaurantapi.dto.response.PresaResponseDTO;
import com.elbuensabor.restaurantapi.exception.ResourceNotFoundException;
import com.elbuensabor.restaurantapi.mapper.MenuDiaMapper;
import com.elbuensabor.restaurantapi.mapper.MenuMapper;
import com.elbuensabor.restaurantapi.mapper.PresaMapper;
import com.elbuensabor.restaurantapi.model.*;
import com.elbuensabor.restaurantapi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuDiaService {

    private final PlatoMenuDiaRepository platoMenuDiaRepository;
    private final PresaDiaRepository presaDiaRepository;
    private final CatalogoPlatoMenuRepository catalogoPlatoMenuRepository;
    private final PresaRepository presaRepository;
    private final PlatoMenuPresaRepository platoMenuPresaRepository;
    private final MenuMapper menuMapper;
    private final PresaMapper presaMapper;
    private final MenuDiaMapper menuDiaMapper;

    @Transactional
    public MenuDiaConfiguradoResponseDTO configurarMenuDia(ConfigurarMenuDiaRequestDTO request) {
        LocalDate hoy = LocalDate.now();

        List<ConfigurarMenuDiaRequestDTO.PlatoDiaItemDTO> platosRequest =
                request.getPlatos() != null ? request.getPlatos() : List.of();
        List<ConfigurarMenuDiaRequestDTO.PresaDiaItemDTO> presasRequest =
                request.getPresas() != null ? request.getPresas() : List.of();

        // 1. Calcular el stock de presas una sola vez (evita O(n²))
        Map<Long, Integer> stockPresas = presasRequest.stream()
                .collect(Collectors.toMap(
                        ConfigurarMenuDiaRequestDTO.PresaDiaItemDTO::getPresaId,
                        item -> item.getStock() != null ? item.getStock() : 0,
                        (existente, nuevo) -> nuevo
                ));

        // 2. Upsert de platos del día: actualizar el registro existente o insertar uno nuevo
        List<PlatoMenuResponseDTO> platosDTO = new ArrayList<>();
        for (ConfigurarMenuDiaRequestDTO.PlatoDiaItemDTO item : platosRequest) {
            CatalogoPlatoMenu plato = catalogoPlatoMenuRepository.findById(item.getCatalogoPlatoMenuId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plato no encontrado con ID: " + item.getCatalogoPlatoMenuId()));

            PlatoMenuDia platoDia = platoMenuDiaRepository.buscarPorPlatoYFecha(plato.getId(), hoy)
                    .orElseGet(() -> menuDiaMapper.toEntity(item, plato, hoy));

            int stock = item.getStock() != null ? item.getStock() : 0;
            platoDia.setStock(stock);
            platoDia.setDisponible(stock > 0);
            platoDia = platoMenuDiaRepository.save(platoDia);

            // Obtener presas asociadas a este plato
            List<PlatoMenuPresa> presasAsociadas = platoMenuPresaRepository.findByCatalogoPlatoMenuId(plato.getId());

            platosDTO.add(menuMapper.toDTO(platoDia, presasAsociadas, stockPresas));
        }

        // 3. Upsert del stock de presas del día
        List<PresaResponseDTO> presasDTO = new ArrayList<>();
        for (ConfigurarMenuDiaRequestDTO.PresaDiaItemDTO item : presasRequest) {
            Presa presa = presaRepository.findById(item.getPresaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Presa no encontrada con ID: " + item.getPresaId()));

            PresaDia presaDia = presaDiaRepository.buscarPorPresaYFecha(presa.getId(), hoy)
                    .orElseGet(() -> menuDiaMapper.toEntity(item, presa, hoy));

            presaDia.setStock(item.getStock() != null ? item.getStock() : 0);
            presaDia = presaDiaRepository.save(presaDia);

            presasDTO.add(presaMapper.toResponseDTO(presaDia));
        }

        // 4. Retornar respuesta
        return menuDiaMapper.toConfiguradoResponseDTO(hoy, platosDTO, presasDTO);
    }

    public MenuDiaConfiguradoResponseDTO obtenerMenuDiaConfigurado() {
        LocalDate hoy = LocalDate.now();

        // OPTIMIZACIÓN: Usar buscarConRelaciones para evitar N+1
        List<PlatoMenuDia> platosDelDia = platoMenuDiaRepository.buscarConRelaciones(hoy);
        List<PresaDia> presasDelDia = presaDiaRepository.findByFecha(hoy);

        Map<Long, Integer> stockPresas = presasDelDia.stream()
                .collect(Collectors.toMap(pd -> pd.getPresa().getId(), PresaDia::getStock));

        List<PlatoMenuResponseDTO> platosDTO = platosDelDia.stream()
                .map(platoDia -> {
                    // Las presas ya vienen cargadas, no necesitamos consultar el repository de nuevo
                    List<PlatoMenuPresa> presasAsociadas = platoDia.getCatalogoPlatoMenu().getPlatoMenuPresas();
                    return menuMapper.toDTO(platoDia, presasAsociadas, stockPresas);
                })
                .collect(Collectors.toList());

        List<PresaResponseDTO> presasDTO = presasDelDia.stream()
                .map(presaMapper::toResponseDTO)
                .collect(Collectors.toList());

        return menuDiaMapper.toConfiguradoResponseDTO(hoy, platosDTO, presasDTO);
    }
}
