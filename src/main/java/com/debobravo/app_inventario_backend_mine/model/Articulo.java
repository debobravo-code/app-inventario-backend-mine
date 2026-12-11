package com.debobravo.app_inventario_backend_mine.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "articulos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Articulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private Integer stockMinimo = 15;

    @Column(nullable = false)
    private Integer unidadesPorEnvase = 1;

    @Column(nullable = false)
    private Integer envasesPorCaja = 1;

    private LocalDate fechaVencimiento;

    @Column(nullable = false)
    private Boolean favorito = false;

    @Column(nullable = false)
    private Boolean activo = true;
}