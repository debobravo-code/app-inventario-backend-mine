package com.debobravo.app_inventario_backend_mine.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockResponseDTO {

    private Long id;
    private Long articuloId;
    private String articuloNombre;
    private Long ubicacionId;
    private String ubicacionNombre;
    private Integer cantidad;
}