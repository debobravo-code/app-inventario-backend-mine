package com.debobravo.app_inventario_backend_mine.service;

import com.debobravo.app_inventario_backend_mine.model.Articulo;
import com.debobravo.app_inventario_backend_mine.model.Ubicacion;
import com.debobravo.app_inventario_backend_mine.model.Movimiento;
import com.debobravo.app_inventario_backend_mine.model.TipoMovimiento;

import com.debobravo.app_inventario_backend_mine.repository.ArticuloRepository;
import com.debobravo.app_inventario_backend_mine.repository.UbicacionRepository;
import com.debobravo.app_inventario_backend_mine.repository.MovimientoRepository;

import com.debobravo.app_inventario_backend_mine.dto.MovimientoRequestDTO;
import com.debobravo.app_inventario_backend_mine.dto.MovimientoResponseDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final ArticuloRepository articuloRepository;
    private final UbicacionRepository ubicacionRepository;
    private final StockService stockService;

    public List<MovimientoResponseDTO> listar() {
        return movimientoRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<MovimientoResponseDTO> listarPorArticulo(Long articuloId) {
        return movimientoRepository
                .findByArticuloIdOrderByFechaDesc(articuloId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<MovimientoResponseDTO> listarPorTipo(TipoMovimiento tipo) {
        return movimientoRepository
                .findByTipoMovimientoOrderByFechaDesc(tipo)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<MovimientoResponseDTO> listarPorFecha(
            LocalDateTime inicio, LocalDateTime fin) {

        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "El rango de fechas no es valido");
        }

        return movimientoRepository
                .findByFechaBetweenOrderByFechaDesc(inicio, fin)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional
    public MovimientoResponseDTO registrar(MovimientoRequestDTO request) {

        Articulo articulo = articuloRepository
                .findById(request.getArticuloId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Articulo no encontrado"));

        if (!articulo.getActivo()) {
            throw new IllegalArgumentException(
                    "El articulo se encuentra desactivado");
        }

        TipoMovimiento tipo = request.getTipoMovimiento();
        Integer cantidad = request.getCantidad();

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento es obligatorio");
        }

        if (cantidad == null || cantidad == 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser distinta de cero");
        }

        if (tipo != TipoMovimiento.AJUSTE && cantidad < 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        Ubicacion origen = buscarUbicacion(
                request.getUbicacionOrigenId());

        Ubicacion destino = buscarUbicacion(
                request.getUbicacionDestinoId());

        switch (tipo) {

            case ENTRADA -> {

                validarUbicaciones(origen, destino, false, true);

                stockService.aumentarStock(
                        articulo.getId(),
                        destino.getId(),
                        cantidad);
            }

            case SALIDA -> {

                validarUbicaciones(origen, destino, true, false);

                stockService.disminuirStock(
                        articulo.getId(),
                        origen.getId(),
                        cantidad);
            }

            case TRASPASO -> {

                validarUbicaciones(origen, destino, true, true);

                if (origen.getId().equals(destino.getId())) {
                    throw new IllegalArgumentException(
                            "El origen y el destino deben ser diferentes");
                }

                stockService.disminuirStock(
                        articulo.getId(),
                        origen.getId(),
                        cantidad);

                stockService.aumentarStock(
                        articulo.getId(),
                        destino.getId(),
                        cantidad);
            }

            case AJUSTE -> {

                if (cantidad > 0) {

                    validarUbicaciones(origen, destino, false, true);

                    stockService.aumentarStock(
                            articulo.getId(),
                            destino.getId(),
                            cantidad);

                } else {

                    validarUbicaciones(origen, destino, true, false);

                    stockService.disminuirStock(
                            articulo.getId(),
                            origen.getId(),
                            Math.negateExact(cantidad));
                }
            }
        }

        Movimiento movimiento = new Movimiento();

        movimiento.setArticulo(articulo);
        movimiento.setTipoMovimiento(tipo);
        movimiento.setUbicacionOrigen(origen);
        movimiento.setUbicacionDestino(destino);
        movimiento.setCantidad(cantidad);
        movimiento.setObservacion(request.getObservacion());

        return convertirDTO(
                movimientoRepository.save(movimiento));
    }

    private Ubicacion buscarUbicacion(Long id) {

        if (id == null) {
            return null;
        }

        Ubicacion ubicacion = ubicacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ubicacion no encontrada"));

        if (!ubicacion.getActivo()) {
            throw new IllegalArgumentException(
                    "La ubicacion se encuentra desactivada");
        }

        return ubicacion;
    }

    private void validarUbicaciones(
            Ubicacion origen,
            Ubicacion destino,
            boolean requiereOrigen,
            boolean requiereDestino) {

        if (requiereOrigen != (origen != null)) {
            throw new IllegalArgumentException(
                    "Ubicacion de origen incorrecta para este movimiento");
        }

        if (requiereDestino != (destino != null)) {
            throw new IllegalArgumentException(
                    "Ubicacion de destino incorrecta para este movimiento");
        }
    }

    private MovimientoResponseDTO convertirDTO(Movimiento movimiento) {

        Ubicacion origen = movimiento.getUbicacionOrigen();
        Ubicacion destino = movimiento.getUbicacionDestino();

        return new MovimientoResponseDTO(
                movimiento.getId(),
                movimiento.getArticulo().getId(),
                movimiento.getArticulo().getNombre(),
                movimiento.getTipoMovimiento(),
                origen != null ? origen.getId() : null,
                origen != null ? origen.getNombre() : null,
                destino != null ? destino.getId() : null,
                destino != null ? destino.getNombre() : null,
                movimiento.getCantidad(),
                movimiento.getFecha(),
                movimiento.getObservacion()
        );
    }
}