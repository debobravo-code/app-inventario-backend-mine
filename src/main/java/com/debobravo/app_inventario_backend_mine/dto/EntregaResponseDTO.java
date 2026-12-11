package com.debobravo.app_inventario_backend_mine.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntregaResponseDTO {

    private Long id;

    private Long destinoId;
    private String destinoNombre;

    private Long ubicacionOrigenId;
    private String ubicacionOrigenNombre;

    private LocalDateTime fecha;

    private String entregadoPor;
    private String recibidoPor;
    private String observacion;

    private List<DetalleEntregaResponseDTO> detalles;

    private Integer totalArticulos;
    private Integer totalUnidades;
}