package com.debobravo.app_inventario_backend_mine.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "detalles_entrega",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"entrega_id", "articulo_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrega_id", nullable = false)
    private Entrega entrega;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "articulo_id", nullable = false)
    private Articulo articulo;

    @Column(nullable = false)
    private Integer cantidad;
}