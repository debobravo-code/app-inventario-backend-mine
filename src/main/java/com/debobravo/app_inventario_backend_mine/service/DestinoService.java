package com.debobravo.app_inventario_backend_mine.service;

import com.debobravo.app_inventario_backend_mine.model.Destino;
import com.debobravo.app_inventario_backend_mine.repository.DestinoRepository;
import com.debobravo.app_inventario_backend_mine.dto.DestinoRequestDTO;
import com.debobravo.app_inventario_backend_mine.dto.DestinoResponseDTO;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DestinoService {

    private final DestinoRepository destinoRepository;

    public List<DestinoResponseDTO> listar() {
        return destinoRepository.findByActivoTrue()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public DestinoResponseDTO obtenerPorId(Long id) {

        Destino destino = destinoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Destino no encontrado"));

        return convertirDTO(destino);
    }

    @Transactional
    public DestinoResponseDTO crear(DestinoRequestDTO request) {

        String nombre = request.getNombre().trim();

        if (destinoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                    "Ya existe un destino con ese nombre");
        }

        Destino destino = new Destino();

        destino.setNombre(nombre);
        destino.setDescripcion(request.getDescripcion());
        destino.setActivo(true);

        Destino guardado = destinoRepository.save(destino);

        return convertirDTO(guardado);
    }

    private DestinoResponseDTO convertirDTO(Destino destino) {

        return new DestinoResponseDTO(
                destino.getId(),
                destino.getNombre(),
                destino.getDescripcion(),
                destino.getActivo()
        );
    }
}