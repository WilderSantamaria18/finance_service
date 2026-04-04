package com.idat.pe.finance_service.dto.response;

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
public class BalanceResponse {

    // Fechas del rango del reporte (Opcionales si es histórico global)
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    // Resumen General
    private BigDecimal totalIngresos;
    private BigDecimal totalGastos;
    private BigDecimal balance; // Ingresos - Gastos

    // Desglose (El resumen me muestra cuánto he gastado en cada categoría)
    private List<CategoriaResumenDto> gastosPorCategoria;
    private List<CategoriaResumenDto> ingresosPorCategoria;
}
