package com.debobravo.app_inventario_backend_mine.repository;

import com.debobravo.app_inventario_backend_mine.model.Movimiento;
import com.debobravo.app_inventario_backend_mine.model.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findAllByOrderByFechaDesc();

    List<Movimiento> findByArticuloIdOrderByFechaDesc(Long articuloId);

    List<Movimiento> findByTipoMovimientoOrderByFechaDesc(
            TipoMovimiento tipoMovimiento);

    List<Movimiento> findByFechaBetweenOrderByFechaDesc(
            LocalDateTime inicio, LocalDateTime fin);
}