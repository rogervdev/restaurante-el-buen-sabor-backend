package com.elbuensabor.restaurantapi.config;

import com.elbuensabor.restaurantapi.model.Configuracion;
import com.elbuensabor.restaurantapi.model.Rol;
import com.elbuensabor.restaurantapi.model.Usuario;
import com.elbuensabor.restaurantapi.repository.ConfiguracionRepository;
import com.elbuensabor.restaurantapi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@elbuensabor.com";
    private static final String ADMIN_PASSWORD = "admin123";

    private static final String CAJERA_EMAIL = "cajera@elbuensabor.com";
    private static final String CAJERA_PASSWORD = "cajera123";

    private final UsuarioRepository usuarioRepository;
    private final ConfiguracionRepository configuracionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        inicializarUsuarios();
        inicializarConfiguracion();
    }

    private void inicializarUsuarios() {
        crearUsuarioSiNoExiste("Administrador", ADMIN_EMAIL, ADMIN_PASSWORD, Rol.ADMIN);
        crearUsuarioSiNoExiste("Cajera", CAJERA_EMAIL, CAJERA_PASSWORD, Rol.CAJERA);
    }

    private void crearUsuarioSiNoExiste(String nombre, String email, String rawPassword, Rol rol) {
        if (usuarioRepository.findByEmail(email).isEmpty()) {
            Usuario usuario = Usuario.builder()
                    .nombre(nombre)
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .rol(rol)
                    .activo(true)
                    .build();

            usuarioRepository.save(usuario);
            log.info("Usuario {} por defecto creado: {}", rol, email);
        }
    }

    private void inicializarConfiguracion() {
        if (configuracionRepository.count() == 0) {
            Configuracion config = Configuracion.builder()
                    .precioMenu(10.0)
                    .precioMenuSinEntrada(8.0)
                    .costoDescartable(2.0)
                    .costoDelivery(2.0)
                    .build();

            configuracionRepository.save(config);
            log.info("Configuración inicial de precios creada por defecto.");
        }
    }
}