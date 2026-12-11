package com.debobravo.app_inventario_backend_mine.repository;

import com.debobravo.app_inventario_backend_mine.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByArticuloId(Long articuloId);

    List<Stock> findByUbicacionId(Long ubicacionId);

    Optional<Stock> findByArticuloIdAndUbicacionId(
            Long articuloId, Long ubicacionId);
}