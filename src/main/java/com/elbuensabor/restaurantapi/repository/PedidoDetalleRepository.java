package com.elbuensabor.restaurantapi.repository;

import com.elbuensabor.restaurantapi.model.PedidoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Long> {

    boolean existsByPresaId(Long presaId);

    boolean existsByCatalogoPlatoCartaId(Long catalogoPlatoCartaId);

    @Query("SELECT COUNT(d) FROM PedidoDetalle d " +
            "WHERE d.catalogoPlatoMenu.id = :platoId " +
            "OR d.entrada.id = :platoId " +
            "OR d.bebida.id = :platoId")
    long countByCatalogoPlatoMenuId(@Param("platoId") Long platoId);
}