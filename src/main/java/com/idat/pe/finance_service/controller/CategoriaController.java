package com.idat.pe.finance_service.controller;

import com.idat.pe.finance_service.dto.GenericResponse;
import com.idat.pe.finance_service.dto.request.CategoriaRequest;
import com.idat.pe.finance_service.dto.response.CategoriaResponse;
import com.idat.pe.finance_service.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finanzas/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<GenericResponse<CategoriaResponse>> crearCategoria(
            @Valid @RequestBody CategoriaRequest request) {
            
        CategoriaResponse response = categoriaService.crearCategoria(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(
                GenericResponse.<CategoriaResponse>builder()
                        .success(true)
                        .message("Categoría creada exitosamente")
                        .data(response)
                        .build()
        );
    }

    @GetMapping
    public ResponseEntity<GenericResponse<List<CategoriaResponse>>> listarCategorias(
            @RequestParam(required = false) String tipo) {
            
        List<CategoriaResponse> categorias = categoriaService.listarCategorias(tipo);
        
        return ResponseEntity.ok(
                GenericResponse.<List<CategoriaResponse>>builder()
                        .success(true)
                        .message("Categorías listadas exitosamente")
                        .data(categorias)
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenericResponse<CategoriaResponse>> actualizarCategoria(
            @PathVariable Integer id,
            @Valid @RequestBody CategoriaRequest request) {
            
        CategoriaResponse response = categoriaService.actualizarCategoria(id, request);
        
        return ResponseEntity.ok(
                GenericResponse.<CategoriaResponse>builder()
                        .success(true)
                        .message("Categoría actualizada exitosamente")
                        .data(response)
                        .build()
        );
    }
}
