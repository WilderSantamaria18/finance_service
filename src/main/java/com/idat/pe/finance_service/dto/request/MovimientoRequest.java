package com.idat.pe.finance_service.dto.request;

import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequest {

    @NotNull(message = "El tipo de movimiento es obligatorio (INGRESO o GASTO)")
    private TipoMovimiento tipo;

    @NotBlank(message = "El concepto es obligatorio")
    private String concepto;

    // HU-07: El sistema verifica que los montos sean números, positivos
    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser un número positivo mayor a cero")
    private BigDecimal monto;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotBlank(message = "La categoría es obligatoria (ej. COMIDA, TRABAJO)")
    private String categoriaNombre;

    // Opcionales
    private String metodoPagoNombre;
    private String descripcion;
    private String lugar;
}
