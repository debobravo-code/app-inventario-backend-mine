package com.debobravo.app_inventario_backend_mine.dto;

import com.debobravo.app_inventario_backend_mine.model.TipoMovimiento;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoResponseDTO {

    private Long id;
    private Long articuloId;
    private String articuloNombre;
    private TipoMovimiento tipoMovimiento;

    private Long ubicacionOrigenId;
    private String ubicacionOrigenNombre;

    private Long ubicacionDestinoId;
    private String ubicacionDestinoNombre;

    private Integer cantidad;
    private LocalDateTime fecha;
    private String observacion;
}