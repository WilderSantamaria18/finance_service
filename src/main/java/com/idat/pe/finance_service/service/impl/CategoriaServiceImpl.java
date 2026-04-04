package com.idat.pe.finance_service.service.impl;

import com.idat.pe.finance_service.dto.request.CategoriaRequest;
import com.idat.pe.finance_service.dto.response.CategoriaResponse;
import com.idat.pe.finance_service.entity.Categoria;
import com.idat.pe.finance_service.repository.CategoriaRepository;
import com.idat.pe.finance_service.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Override
    public CategoriaResponse crearCategoria(CategoriaRequest request) {
        // Verificar si ya existe una categoría con ese nombre
        if (categoriaRepository.findByNombre(request.getNombre().toUpperCase()).isPresent()) {
            throw new RuntimeException("Ya existe una categoría con el nombre: " + request.getNombre());
        }

        Categoria categoria = Categoria.builder()
                .nombre(request.getNombre().toUpperCase())
                .tipo(request.getTipo().toUpperCase())
                .descripcion(request.getDescripcion())
                .build();

        Categoria guardada = categoriaRepository.save(categoria);
        return mapToResponse(guardada);
    }

    @Override
    public List<CategoriaResponse> listarCategorias(String tipo) {
        List<Categoria> categorias;
        
        if (tipo != null && !tipo.isBlank()) {
            categorias = categoriaRepository.findByTipo(tipo.toUpperCase());
        } else {
            categorias = categoriaRepository.findAll();
        }

        return categorias.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CategoriaResponse actualizarCategoria(Integer id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + id));

        // Si cambia el nombre, verificar que el nuevo nombre no exista
        if (!categoria.getNombre().equalsIgnoreCase(request.getNombre())) {
            if (categoriaRepository.findByNombre(request.getNombre().toUpperCase()).isPresent()) {
                throw new RuntimeException("Ya existe otra categoría con el nombre: " + request.getNombre());
            }
        }

        categoria.setNombre(request.getNombre().toUpperCase());
        categoria.setTipo(request.getTipo().toUpperCase());
        categoria.setDescripcion(request.getDescripcion());

        Categoria actualizada = categoriaRepository.save(categoria);
        return mapToResponse(actualizada);
    }

    private CategoriaResponse mapToResponse(Categoria categoria) {
        return CategoriaResponse.builder()
                .id(categoria.getId())
                .nombre(categoria.getNombre())
                .tipo(categoria.getTipo())
                .descripcion(categoria.getDescripcion())
                .build();
    }
}
