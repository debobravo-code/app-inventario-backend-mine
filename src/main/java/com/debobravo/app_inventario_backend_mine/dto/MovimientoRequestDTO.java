package com.debobravo.app_inventario_backend_mine.dto;

import com.debobravo.app_inventario_backend_mine.model.TipoMovimiento;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequestDTO {

    @NotNull(message = "El articulo es obligatorio")
    @Positive(message = "El ID del articulo debe ser positivo")
    private Long articuloId;

    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipoMovimiento;

    @Positive(message = "El ID de la ubicacion de origen debe ser positivo")
    private Long ubicacionOrigenId;

    @Positive(message = "El ID de la ubicacion de destino debe ser positivo")
    private Long ubicacionDestinoId;

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    @Size(max = 500, message = "La observacion no puede superar los 500 caracteres")
    private String observacion;
}