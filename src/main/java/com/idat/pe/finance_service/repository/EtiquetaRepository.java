package com.idat.pe.finance_service.repository;

import com.idat.pe.finance_service.entity.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EtiquetaRepository extends JpaRepository<Etiqueta, Integer> {
    
    Optional<Etiqueta> findByNombreAndUsuarioId(String nombre, Integer usuarioId);
}
