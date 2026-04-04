package com.idat.pe.finance_service.dto.response;

import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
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
public class MovimientoResponse {
    
    private Integer id;
    private TipoMovimiento tipo;
    private String concepto;
    private BigDecimal monto;
    private LocalDate fecha;
    private String categoria;
    private String metodoPago;
    private String descripcion;
    private String lugar;
}
