package com.debobravo.app_inventario_backend_mine.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntregaRequestDTO {

    @NotNull(message = "El destino es obligatorio")
    @Positive(message = "El ID del destino debe ser positivo")
    private Long destinoId;

    @NotNull(message = "La ubicacion de origen es obligatoria")
    @Positive(message = "El ID de la ubicacion debe ser positivo")
    private Long ubicacionOrigenId;

    @NotBlank(message = "Debe indicar quien entrega los insumos")
    @Size(max = 150)
    private String entregadoPor;

    @NotBlank(message = "Debe indicar quien recibe los insumos")
    @Size(max = 150)
    private String recibidoPor;

    @Size(max = 500, message = "La observacion no puede superar los 500 caracteres")
    private String observacion;

    @NotEmpty(message = "La entrega debe contener al menos un articulo")
    @Valid
    private List<@NotNull DetalleEntregaRequestDTO> detalles;
}