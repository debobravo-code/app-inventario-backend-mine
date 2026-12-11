package com.debobravo.app_inventario_backend_mine.service;

import com.debobravo.app_inventario_backend_mine.model.Ubicacion;
import com.debobravo.app_inventario_backend_mine.repository.UbicacionRepository;
import com.debobravo.app_inventario_backend_mine.dto.UbicacionRequestDTO;
import com.debobravo.app_inventario_backend_mine.dto.UbicacionResponseDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UbicacionService {

    private final UbicacionRepository ubicacionRepository;

    public List<UbicacionResponseDTO> listar() {
        return ubicacionRepository.findByActivoTrue()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public UbicacionResponseDTO obtenerPorId(Long id) {
        Ubicacion ubicacion = ubicacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ubicacion no encontrada"));

        return convertirDTO(ubicacion);
    }

    @Transactional
    public UbicacionResponseDTO crear(UbicacionRequestDTO request) {

        String nombre = request.getNombre().trim();

        if (ubicacionRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                    "Ya existe una ubicacion con ese nombre");
        }

        Ubicacion ubicacion = new Ubicacion();

        ubicacion.setNombre(nombre);
        ubicacion.setDescripcion(request.getDescripcion());
        ubicacion.setActivo(true);

        Ubicacion guardada = ubicacionRepository.save(ubicacion);

        return convertirDTO(guardada);
    }

    private UbicacionResponseDTO convertirDTO(Ubicacion ubicacion) {

        return new UbicacionResponseDTO(
                ubicacion.getId(),
                ubicacion.getNombre(),
                ubicacion.getDescripcion(),
                ubicacion.getActivo()
        );
    }
}