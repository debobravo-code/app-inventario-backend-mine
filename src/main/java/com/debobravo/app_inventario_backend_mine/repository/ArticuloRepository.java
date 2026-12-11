package com.debobravo.app_inventario_backend_mine.repository;

import com.debobravo.app_inventario_backend_mine.model.Articulo;
import com.debobravo.app_inventario_backend_mine.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticuloRepository extends JpaRepository<Articulo, Long> {

    List<Articulo> findByActivoTrue();

    List<Articulo> findByCategoriaAndActivoTrue(Categoria categoria);

    List<Articulo> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);

    List<Articulo> findByFavoritoTrueAndActivoTrue();
}