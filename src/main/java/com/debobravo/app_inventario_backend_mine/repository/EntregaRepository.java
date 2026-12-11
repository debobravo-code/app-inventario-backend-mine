package com.debobravo.app_inventario_backend_mine.repository;

import com.debobravo.app_inventario_backend_mine.model.Entrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EntregaRepository extends JpaRepository<Entrega, Long> {

    List<Entrega> findAllByOrderByFechaDesc();

    List<Entrega> findByDestinoIdOrderByFechaDesc(Long destinoId);

    List<Entrega> findByUbicacionOrigenIdOrderByFechaDesc(Long ubicacionId);

    List<Entrega> findByFechaBetweenOrderByFechaDesc(
            LocalDateTime inicio, LocalDateTime fin);

    List<Entrega> findByDestinoIdAndFechaBetweenOrderByFechaDesc(
            Long destinoId, LocalDateTime inicio, LocalDateTime fin);
}