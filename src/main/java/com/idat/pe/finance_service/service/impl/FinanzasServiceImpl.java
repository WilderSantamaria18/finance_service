package com.idat.pe.finance_service.service.impl;

import com.idat.pe.finance_service.dto.request.MovimientoRequest;
import com.idat.pe.finance_service.dto.response.BalanceResponse;
import com.idat.pe.finance_service.dto.response.CategoriaResumenDto;
import com.idat.pe.finance_service.dto.response.MovimientoResponse;
import com.idat.pe.finance_service.entity.Categoria;
import com.idat.pe.finance_service.entity.MetodoPago;
import com.idat.pe.finance_service.entity.Movimiento;
import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import com.idat.pe.finance_service.repository.CategoriaRepository;
import com.idat.pe.finance_service.repository.MetodoPagoRepository;
import com.idat.pe.finance_service.repository.MovimientoRepository;
import com.idat.pe.finance_service.service.FinanzasService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanzasServiceImpl implements FinanzasService {

    private final MovimientoRepository movimientoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MetodoPagoRepository metodoPagoRepository;

    @Override
    public MovimientoResponse registrarMovimiento(Integer usuarioId, MovimientoRequest request) {
        
        // 1. Buscar Categoria. Si no existe, lanza error
        Categoria categoria = categoriaRepository.findByNombre(request.getCategoriaNombre().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + request.getCategoriaNombre()));
                
        // 2. Buscar Método de Pago (opcional)
        MetodoPago metodoPago = null;
        if (request.getMetodoPagoNombre() != null && !request.getMetodoPagoNombre().isBlank()) {
            metodoPago = metodoPagoRepository.findByNombre(request.getMetodoPagoNombre().toUpperCase())
                    .orElseThrow(() -> new RuntimeException("Método de pago no encontrado: " + request.getMetodoPagoNombre()));
        }

        // 3. Crear entidad y guardar en BD
        Movimiento movimiento = Movimiento.builder()
                .usuarioId(usuarioId)
                .tipo(request.getTipo())
                .concepto(request.getConcepto())
                .monto(request.getMonto())
                .fecha(request.getFecha())
                .categoria(categoria)
                .metodoPago(metodoPago)
                .descripcion(request.getDescripcion())
                .lugar(request.getLugar())
                .build();

        Movimiento guardado = movimientoRepository.save(movimiento);
        
        return mapToResponse(guardado);
    }

    @Override
    public List<MovimientoResponse> obtenerHistorial(Integer usuarioId, TipoMovimiento tipo, LocalDate fechaInicio, LocalDate fechaFin) {
        List<Movimiento> movimientos;

        if (fechaInicio != null && fechaFin != null) {
            movimientos = movimientoRepository.findByUsuarioIdAndFechaBetweenOrderByFechaDesc(usuarioId, fechaInicio, fechaFin);
        } else if (tipo != null) {
            movimientos = movimientoRepository.findByUsuarioIdAndTipoOrderByFechaDesc(usuarioId, tipo);
        } else {
            movimientos = movimientoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
        }

        return movimientos.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BalanceResponse obtenerBalance(Integer usuarioId, LocalDate fechaInicio, LocalDate fechaFin) {
        BigDecimal totalIngresos;
        BigDecimal totalGastos;
        List<Movimiento> todosLosMovimientos;

        if (fechaInicio != null && fechaFin != null) {
            totalIngresos = movimientoRepository.sumMontoByUsuarioAndTipoAndFechas(usuarioId, TipoMovimiento.INGRESO, fechaInicio, fechaFin);
            totalGastos = movimientoRepository.sumMontoByUsuarioAndTipoAndFechas(usuarioId, TipoMovimiento.GASTO, fechaInicio, fechaFin);
            todosLosMovimientos = movimientoRepository.findByUsuarioIdAndFechaBetweenOrderByFechaDesc(usuarioId, fechaInicio, fechaFin);
        } else {
            totalIngresos = movimientoRepository.sumMontoByUsuarioAndTipo(usuarioId, TipoMovimiento.INGRESO);
            totalGastos = movimientoRepository.sumMontoByUsuarioAndTipo(usuarioId, TipoMovimiento.GASTO);
            todosLosMovimientos = movimientoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
        }

        BigDecimal balance = totalIngresos.subtract(totalGastos);

        // HU-07: Mostrar cuánto se gastó y se ingresó por cada categoría
        List<CategoriaResumenDto> gastosPorCategoria = agruparPorCategoria(todosLosMovimientos, TipoMovimiento.GASTO);
        List<CategoriaResumenDto> ingresosPorCategoria = agruparPorCategoria(todosLosMovimientos, TipoMovimiento.INGRESO);

        return BalanceResponse.builder()
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .totalIngresos(totalIngresos)
                .totalGastos(totalGastos)
                .balance(balance)
                .gastosPorCategoria(gastosPorCategoria)
                .ingresosPorCategoria(ingresosPorCategoria)
                .build();
    }
    
    // --- MÉTODOS PRIVADOS DE UTILIDAD ---

    private List<CategoriaResumenDto> agruparPorCategoria(List<Movimiento> movimientos, TipoMovimiento tipo) {
        // Filtramos por el tipo y agrupamos por nombre de categoría
        Map<String, List<Movimiento>> agrupados = movimientos.stream()
                .filter(m -> m.getTipo().equals(tipo))
                .collect(Collectors.groupingBy(m -> m.getCategoria().getNombre()));

        return agrupados.entrySet().stream()
                .map(entry -> {
                    BigDecimal sumaMonto = entry.getValue().stream()
                            .map(Movimiento::getMonto)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                            
                    return CategoriaResumenDto.builder()
                            .categoria(entry.getKey())
                            .montoTotal(sumaMonto)
                            .cantidadMovimientos((long) entry.getValue().size())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private MovimientoResponse mapToResponse(Movimiento movimiento) {
        return MovimientoResponse.builder()
                .id(movimiento.getId())
                .tipo(movimiento.getTipo())
                .concepto(movimiento.getConcepto())
                .monto(movimiento.getMonto())
                .fecha(movimiento.getFecha())
                .categoria(movimiento.getCategoria().getNombre())
                .metodoPago(movimiento.getMetodoPago() != null ? movimiento.getMetodoPago().getNombre() : null)
                .descripcion(movimiento.getDescripcion())
                .lugar(movimiento.getLugar())
                .build();
    }
}
