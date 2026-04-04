package com.idat.pe.finance_service.entity;

import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "movimiento")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "usuario_id", nullable = false)
    private Integer usuarioId; // HU-07: ID del usuario obtenido del Token JWT (sin FK cruzada hacia Auth DB)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo; // INGRESO o GASTO

    @Column(nullable = false, length = 200)
    private String concepto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto; // HU-07: Solo montos positivos permitidos (Validaremos en el DTO/Service)

    @Column(nullable = false)
    private LocalDate fecha; // HU-07: Filtro por rango de fechas

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria; // HU-07: Desglose por categoría (Trabajo, Pasajes, etc)

    // AHORA SON OBLIGATORIOS
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metodo_pago_id", nullable = false)
    private MetodoPago metodoPago; 

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(length = 100, nullable = false)
    private String lugar;

    @Column(name = "es_recurrente", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private Boolean esRecurrente = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @ManyToMany
    @JoinTable(
            name = "movimiento_etiqueta",
            joinColumns = @JoinColumn(name = "movimiento_id"),
            inverseJoinColumns = @JoinColumn(name = "etiqueta_id")
    )
    @Builder.Default
    private Set<Etiqueta> etiquetas = new HashSet<>();
}
