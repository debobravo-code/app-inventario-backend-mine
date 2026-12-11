package com.debobravo.app_inventario_backend_mine.service;

import com.debobravo.app_inventario_backend_mine.model.Articulo;
import com.debobravo.app_inventario_backend_mine.model.Ubicacion;
import com.debobravo.app_inventario_backend_mine.model.Stock;
import com.debobravo.app_inventario_backend_mine.repository.StockRepository;
import com.debobravo.app_inventario_backend_mine.repository.ArticuloRepository;
import com.debobravo.app_inventario_backend_mine.repository.UbicacionRepository;
import com.debobravo.app_inventario_backend_mine.dto.StockResponseDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockService {

    private final StockRepository stockRepository;
    private final ArticuloRepository articuloRepository;
    private final UbicacionRepository ubicacionRepository;

    public List<StockResponseDTO> listar() {
        return stockRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<StockResponseDTO> listarPorArticulo(Long articuloId) {
        return stockRepository.findByArticuloId(articuloId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<StockResponseDTO> listarPorUbicacion(Long ubicacionId) {
        return stockRepository.findByUbicacionId(ubicacionId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public Integer obtenerCantidad(Long articuloId, Long ubicacionId) {
        return stockRepository
                .findByArticuloIdAndUbicacionId(articuloId, ubicacionId)
                .map(Stock::getCantidad)
                .orElse(0);
    }

    @Transactional
    public void aumentarStock(Long articuloId, Long ubicacionId, Integer cantidad) {

        validarCantidad(cantidad);

        Stock stock = obtenerOCrearStock(articuloId, ubicacionId);

        stock.setCantidad(
                Math.addExact(stock.getCantidad(), cantidad)
        );

        stockRepository.save(stock);
    }

    @Transactional
    public void disminuirStock(Long articuloId, Long ubicacionId, Integer cantidad) {

        validarCantidad(cantidad);

        Stock stock = obtenerOCrearStock(articuloId, ubicacionId);

        if (stock.getCantidad() < cantidad) {
            throw new IllegalArgumentException(
                    "Stock insuficiente. Disponible: " + stock.getCantidad());
        }

        stock.setCantidad(stock.getCantidad() - cantidad);

        stockRepository.save(stock);
    }

    private Stock obtenerOCrearStock(Long articuloId, Long ubicacionId) {

        Articulo articulo = articuloRepository.findById(articuloId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Articulo no encontrado"));

        Ubicacion ubicacion = ubicacionRepository.findById(ubicacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ubicacion no encontrada"));

        if (!articulo.getActivo()) {
            throw new IllegalArgumentException(
                    "El articulo se encuentra desactivado");
        }

        if (!ubicacion.getActivo()) {
            throw new IllegalArgumentException(
                    "La ubicacion se encuentra desactivada");
        }

        return stockRepository
                .findByArticuloIdAndUbicacionId(articuloId, ubicacionId)
                .orElseGet(() -> {

                    Stock stock = new Stock();

                    stock.setArticulo(articulo);
                    stock.setUbicacion(ubicacion);
                    stock.setCantidad(0);

                    return stock;
                });
    }

    private void validarCantidad(Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }
    }

    private StockResponseDTO convertirDTO(Stock stock) {

        return new StockResponseDTO(
                stock.getId(),
                stock.getArticulo().getId(),
                stock.getArticulo().getNombre(),
                stock.getUbicacion().getId(),
                stock.getUbicacion().getNombre(),
                stock.getCantidad()
        );
    }
}