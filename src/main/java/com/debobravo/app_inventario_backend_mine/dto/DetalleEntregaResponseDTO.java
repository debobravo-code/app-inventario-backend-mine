package com.debobravo.app_inventario_backend_mine.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleEntregaResponseDTO {

    private Long id;
    private Long articuloId;
    private String articuloNombre;
    private Integer cantidad;
}