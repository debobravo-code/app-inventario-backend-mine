package com.debobravo.app_inventario_backend_mine.repository;

import com.debobravo.app_inventario_backend_mine.model.DetalleEntrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleEntregaRepository extends JpaRepository<DetalleEntrega, Long> {

    List<DetalleEntrega> findByEntregaId(Long entregaId);

    List<DetalleEntrega> findByArticuloId(Long articuloId);
}