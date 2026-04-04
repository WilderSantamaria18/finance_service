package com.idat.pe.finance_service.controller;

import com.idat.pe.finance_service.dto.GenericResponse;
import com.idat.pe.finance_service.dto.request.MovimientoRequest;
import com.idat.pe.finance_service.dto.response.BalanceResponse;
import com.idat.pe.finance_service.dto.response.MovimientoResponse;
import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import com.idat.pe.finance_service.service.FinanzasService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/finanzas")
@RequiredArgsConstructor
public class FinanzasController {

    private final FinanzasService finanzasService;

    // HU-07: Registrar ingreso o gasto
    @PostMapping("/movimientos")
    public ResponseEntity<GenericResponse<MovimientoResponse>> registrarMovimiento(
            @Valid @RequestBody MovimientoRequest request) {
            
        Integer usuarioId = obtenerUsuarioAutenticadoId();
        MovimientoResponse response = finanzasService.registrarMovimiento(usuarioId, request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(
                GenericResponse.<MovimientoResponse>builder()
                        .success(true)
                        .message("Movimiento registrado exitosamente")
                        .data(response)
                        .build()
        );
    }

    // HU-07: Listar movimientos por fecha o tipo
    @GetMapping("/movimientos")
    public ResponseEntity<GenericResponse<List<MovimientoResponse>>> obtenerHistorial(
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {

        Integer usuarioId = obtenerUsuarioAutenticadoId();
        List<MovimientoResponse> historial = finanzasService.obtenerHistorial(usuarioId, tipo, fechaInicio, fechaFin);
        
        return ResponseEntity.ok(
                GenericResponse.<List<MovimientoResponse>>builder()
                        .success(true)
                        .message("Historial obtenido exitosamente")
                        .data(historial)
                        .build()
        );
    }

    // HU-07: Resumen general (Balance)
    @GetMapping("/balance")
    public ResponseEntity<GenericResponse<BalanceResponse>> obtenerBalance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {

        Integer usuarioId = obtenerUsuarioAutenticadoId();
        BalanceResponse balance = finanzasService.obtenerBalance(usuarioId, fechaInicio, fechaFin);

        return ResponseEntity.ok(
                GenericResponse.<BalanceResponse>builder()
                        .success(true)
                        .message("Balance calculado exitosamente")
                        .data(balance)
                        .build()
        );
    }

    // Método auxiliar para extraer el ID del usuario desde el Token JWT
    private Integer obtenerUsuarioAutenticadoId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getCredentials() == null) {
            throw new RuntimeException("Usuario no autenticado o token inválido");
        }
        // En nuestro FiltroJwtAuth, guardamos el userId en las credenciales
        return (Integer) authentication.getCredentials();
    }
}
