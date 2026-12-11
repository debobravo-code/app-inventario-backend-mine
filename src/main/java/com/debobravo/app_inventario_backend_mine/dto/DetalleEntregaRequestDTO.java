package com.debobravo.app_inventario_backend_mine.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleEntregaRequestDTO {

    @NotNull(message = "El articulo es obligatorio")
    @Positive(message = "El ID del articulo debe ser positivo")
    private Long articuloId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    private Integer cantidad;
}