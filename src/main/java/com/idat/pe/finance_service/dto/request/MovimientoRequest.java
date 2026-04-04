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
import java.util.List;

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

    // AHORA SON OBLIGATORIOS (Según indicación del usuario)
    @NotBlank(message = "El método de pago es obligatorio")
    private String metodoPagoNombre;
    
    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;
    
    @NotBlank(message = "El lugar es obligatorio")
    private String lugar;
    
    @NotNull(message = "Debe enviar al menos una etiqueta (puede ser una lista vacía pero no nula)")
    private List<String> etiquetas;

    // Opcional: Para indicar si un gasto/ingreso es fijo cada mes
    @Builder.Default
    private Boolean esRecurrente = false;
}
