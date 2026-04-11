package com.idat.pe.finance_service.service.impl;

import com.idat.pe.finance_service.dto.request.MovimientoRequest;
import com.idat.pe.finance_service.dto.response.BalanceResponse;
import com.idat.pe.finance_service.dto.response.CategoriaResumenDto;
import com.idat.pe.finance_service.dto.response.MovimientoResponse;
import com.idat.pe.finance_service.entity.Categoria;
import com.idat.pe.finance_service.entity.Etiqueta;
import com.idat.pe.finance_service.entity.MetodoPago;
import com.idat.pe.finance_service.entity.Movimiento;
import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import com.idat.pe.finance_service.repository.CategoriaRepository;
import com.idat.pe.finance_service.repository.EtiquetaRepository;
import com.idat.pe.finance_service.repository.MetodoPagoRepository;
import com.idat.pe.finance_service.repository.MovimientoRepository;
import com.idat.pe.finance_service.service.FinanzasService;
import com.idat.pe.finance_service.remote.client.UsuarioClient;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanzasServiceImpl implements FinanzasService {

    private final MovimientoRepository movimientoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final UsuarioClient usuarioClient;
    private final HttpServletRequest httpServletRequest;

    @Override
    @Transactional
    public MovimientoResponse registrarMovimiento(Integer usuarioId, MovimientoRequest request) {
        
        // 0. Validar usuario en auth-service
        validarUsuarioExterno(usuarioId);

        // 1. Buscar Categoria. Si no existe, lanza error
        Categoria categoria = categoriaRepository.findByNombre(request.getCategoriaNombre().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + request.getCategoriaNombre()));
                
        // 2. Buscar Método de Pago (Ahora es OBLIGATORIO)
        MetodoPago metodoPago = metodoPagoRepository.findByNombre(request.getMetodoPagoNombre().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado: " + request.getMetodoPagoNombre()));

        // 3. Procesar las Etiquetas (Crearlas si no existen para este usuario)
        Set<Etiqueta> etiquetasMovimiento = new HashSet<>();
        if (request.getEtiquetas() != null && !request.getEtiquetas().isEmpty()) {
            for (String nombreEtiqueta : request.getEtiquetas()) {
                String nombreFormateado = nombreEtiqueta.trim();
                if (!nombreFormateado.isBlank()) {
                    Etiqueta etiqueta = etiquetaRepository.findByNombreAndUsuarioId(nombreFormateado, usuarioId)
                            .orElseGet(() -> {
                                // Si la etiqueta no existe, la creamos y guardamos
                                Etiqueta nuevaEtiqueta = Etiqueta.builder()
                                        .nombre(nombreFormateado)
                                        .usuarioId(usuarioId)
                                        .build();
                                return etiquetaRepository.save(nuevaEtiqueta);
                            });
                    etiquetasMovimiento.add(etiqueta);
                }
            }
        }

        // 4. Crear entidad y guardar en BD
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
                .esRecurrente(request.getEsRecurrente())
                .etiquetas(etiquetasMovimiento)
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
        List<String> nombresEtiquetas = movimiento.getEtiquetas().stream()
                .map(Etiqueta::getNombre)
                .collect(Collectors.toList());
                
        String metodoPagoNombre = null;
        if (movimiento.getMetodoPago() != null) {
            metodoPagoNombre = movimiento.getMetodoPago().getNombre();
        }
                
        return MovimientoResponse.builder()
                .id(movimiento.getId())
                .tipo(movimiento.getTipo())
                .concepto(movimiento.getConcepto())
                .monto(movimiento.getMonto())
                .fecha(movimiento.getFecha())
                .categoria(movimiento.getCategoria().getNombre())
                .metodoPago(metodoPagoNombre)
                .descripcion(movimiento.getDescripcion())
                .lugar(movimiento.getLugar())
                .etiquetas(nombresEtiquetas)
                .esRecurrente(movimiento.getEsRecurrente())
                .build();
    }

    private void validarUsuarioExterno(Integer usuarioId) {
        String authHeader = httpServletRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                usuarioClient.obtenerUsuario(usuarioId, authHeader);
            } catch (Exception e) {
                throw new RuntimeException("Usuario no encontrado o error de comunicación con auth_service");
            }
        } else {
            throw new RuntimeException("Token de autorización no presente");
        }
    }
}
