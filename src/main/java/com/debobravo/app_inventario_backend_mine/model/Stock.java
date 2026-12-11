package com.debobravo.app_inventario_backend_mine.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "stock",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"articulo_id", "ubicacion_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "articulo_id", nullable = false)
    private Articulo articulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ubicacion_id", nullable = false)
    private Ubicacion ubicacion;

    @Column(nullable = false)
    private Integer cantidad = 0;
}