package com.debobravo.app_inventario_backend_mine.dto;

import com.debobravo.app_inventario_backend_mine.model.Categoria;
import lombok.*;

import java.time.LocalDate;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArticuloResponseDTO {

    private Long id;
    private String nombre;
    private Categoria categoria;
    private Integer stockMinimo;
    private Integer unidadesPorEnvase;
    private Integer envasesPorCaja;
    private LocalDate fechaVencimiento;
    private Boolean favorito;
    private Boolean activo;

    private Map<String, Integer> stockPorUbicacion;
    private Integer stockTotal;
    private Boolean stockBajo;
}