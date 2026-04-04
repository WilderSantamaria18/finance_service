package com.idat.pe.finance_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaResumenDto {
    private String categoria;
    private BigDecimal montoTotal;
    private Long cantidadMovimientos;
}
