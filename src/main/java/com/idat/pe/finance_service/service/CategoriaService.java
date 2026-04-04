package com.idat.pe.finance_service.service;

import com.idat.pe.finance_service.dto.request.CategoriaRequest;
import com.idat.pe.finance_service.dto.response.CategoriaResponse;

import java.util.List;

public interface CategoriaService {
    
    CategoriaResponse crearCategoria(CategoriaRequest request);
    
    List<CategoriaResponse> listarCategorias(String tipo);
    
    CategoriaResponse actualizarCategoria(Integer id, CategoriaRequest request);
}
