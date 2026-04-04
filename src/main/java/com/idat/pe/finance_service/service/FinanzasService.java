package com.idat.pe.finance_service.service;

import com.idat.pe.finance_service.dto.request.MovimientoRequest;
import com.idat.pe.finance_service.dto.response.BalanceResponse;
import com.idat.pe.finance_service.dto.response.MovimientoResponse;
import com.idat.pe.finance_service.entity.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

public interface FinanzasService {

    // HU-07: Registrar ingreso o gasto
    MovimientoResponse registrarMovimiento(Integer usuarioId, MovimientoRequest request);

    // HU-07: Historial completo (con o sin filtros)
    List<MovimientoResponse> obtenerHistorial(Integer usuarioId, TipoMovimiento tipo, LocalDate fechaInicio, LocalDate fechaFin);

    // HU-07: Resumen general (Balance, ingresos, gastos y desglose por categoría)
    BalanceResponse obtenerBalance(Integer usuarioId, LocalDate fechaInicio, LocalDate fechaFin);
}
