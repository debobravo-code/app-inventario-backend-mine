package com.debobravo.app_inventario_backend_mine.service;

import com.debobravo.app_inventario_backend_mine.model.*;
import com.debobravo.app_inventario_backend_mine.repository.*;
import com.debobravo.app_inventario_backend_mine.dto.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EntregaService {

    private final EntregaRepository entregaRepository;
    private final DetalleEntregaRepository detalleEntregaRepository;
    private final DestinoRepository destinoRepository;
    private final UbicacionRepository ubicacionRepository;
    private final ArticuloRepository articuloRepository;
    private final MovimientoService movimientoService;

    public List<EntregaResponseDTO> listar() {
        return entregaRepository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public EntregaResponseDTO obtenerPorId(Long id) {

        Entrega entrega = entregaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entrega no encontrada"));

        return convertirDTO(entrega);
    }

    public List<EntregaResponseDTO> listarPorDestino(Long destinoId) {

        return entregaRepository
                .findByDestinoIdOrderByFechaDesc(destinoId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<EntregaResponseDTO> listarPorUbicacion(Long ubicacionId) {

        return entregaRepository
                .findByUbicacionOrigenIdOrderByFechaDesc(ubicacionId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<EntregaResponseDTO> listarPorFecha(
            LocalDateTime inicio, LocalDateTime fin) {

        validarFechas(inicio, fin);

        return entregaRepository
                .findByFechaBetweenOrderByFechaDesc(inicio, fin)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<EntregaResponseDTO> listarPorDestinoYFecha(
            Long destinoId,
            LocalDateTime inicio,
            LocalDateTime fin) {

        validarFechas(inicio, fin);

        return entregaRepository
                .findByDestinoIdAndFechaBetweenOrderByFechaDesc(
                        destinoId, inicio, fin)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional
    public EntregaResponseDTO registrar(EntregaRequestDTO request) {

        Destino destino = destinoRepository
                .findById(request.getDestinoId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Destino no encontrado"));

        Ubicacion origen = ubicacionRepository
                .findById(request.getUbicacionOrigenId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ubicacion no encontrada"));

        if (!destino.getActivo()) {
            throw new IllegalArgumentException(
                    "El destino se encuentra desactivado");
        }

        if (!origen.getActivo()) {
            throw new IllegalArgumentException(
                    "La ubicacion se encuentra desactivada");
        }

        Map<Long, Integer> cantidades =
                agruparDetalles(request.getDetalles());

        Entrega entrega = new Entrega();

        entrega.setDestino(destino);
        entrega.setUbicacionOrigen(origen);
        entrega.setEntregadoPor(request.getEntregadoPor().trim());
        entrega.setRecibidoPor(request.getRecibidoPor().trim());
        entrega.setObservacion(request.getObservacion());

        Entrega guardada = entregaRepository.save(entrega);

        for (Map.Entry<Long, Integer> item : cantidades.entrySet()) {

            Articulo articulo = articuloRepository
                    .findById(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Articulo no encontrado"));

            Integer cantidad = item.getValue();

            MovimientoRequestDTO movimiento = new MovimientoRequestDTO();

            movimiento.setArticuloId(articulo.getId());
            movimiento.setTipoMovimiento(TipoMovimiento.SALIDA);
            movimiento.setUbicacionOrigenId(origen.getId());
            movimiento.setCantidad(cantidad);
            movimiento.setObservacion(
                    "Entrega #" + guardada.getId()
                    + " a " + destino.getNombre());

            movimientoService.registrar(movimiento);

            DetalleEntrega detalle = new DetalleEntrega();

            detalle.setEntrega(guardada);
            detalle.setArticulo(articulo);
            detalle.setCantidad(cantidad);

            detalleEntregaRepository.save(detalle);
        }

        return convertirDTO(guardada);
    }

    private Map<Long, Integer> agruparDetalles(
            List<DetalleEntregaRequestDTO> detalles) {

        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "La entrega debe contener al menos un articulo");
        }

        Map<Long, Integer> cantidades = new TreeMap<>();

        for (DetalleEntregaRequestDTO detalle : detalles) {

            if (detalle == null
                    || detalle.getArticuloId() == null
                    || detalle.getArticuloId() <= 0
                    || detalle.getCantidad() == null
                    || detalle.getCantidad() <= 0) {

                throw new IllegalArgumentException(
                        "Detalle de entrega invalido");
            }

            cantidades.merge(
                    detalle.getArticuloId(),
                    detalle.getCantidad(),
                    Math::addExact
            );
        }

        return cantidades;
    }

    private void validarFechas(
            LocalDateTime inicio, LocalDateTime fin) {

        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "El rango de fechas no es valido");
        }
    }

    private DetalleEntregaResponseDTO convertirDetalleDTO(
            DetalleEntrega detalle) {

        return new DetalleEntregaResponseDTO(
                detalle.getId(),
                detalle.getArticulo().getId(),
                detalle.getArticulo().getNombre(),
                detalle.getCantidad()
        );
    }

    private EntregaResponseDTO convertirDTO(Entrega entrega) {

        List<DetalleEntregaResponseDTO> detalles =
                detalleEntregaRepository.findByEntregaId(entrega.getId())
                        .stream()
                        .map(this::convertirDetalleDTO)
                        .toList();

        int totalArticulos = detalles.size();

        int totalUnidades = detalles.stream()
                .map(DetalleEntregaResponseDTO::getCantidad)
                .reduce(0, Math::addExact);

        return new EntregaResponseDTO(
                entrega.getId(),
                entrega.getDestino().getId(),
                entrega.getDestino().getNombre(),
                entrega.getUbicacionOrigen().getId(),
                entrega.getUbicacionOrigen().getNombre(),
                entrega.getFecha(),
                entrega.getEntregadoPor(),
                entrega.getRecibidoPor(),
                entrega.getObservacion(),
                detalles,
                totalArticulos,
                totalUnidades
        );
    }
}