package com.debobravo.app_inventario_backend_mine.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;
}