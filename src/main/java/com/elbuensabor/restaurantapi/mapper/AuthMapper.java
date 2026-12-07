package com.elbuensabor.restaurantapi.mapper;

import com.elbuensabor.restaurantapi.dto.response.LoginResponseDTO;
import com.elbuensabor.restaurantapi.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public LoginResponseDTO toLoginResponseDTO(Usuario usuario, String token) {
        if (usuario == null) {
            return null;
        }

        return LoginResponseDTO.builder()
                .token(token)
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol() != null ? usuario.getRol().name() : null)
                .build();
    }
}
