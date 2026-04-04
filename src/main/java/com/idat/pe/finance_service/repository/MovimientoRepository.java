package com.idat.pe.finance_service.repository;

import com.idat.pe.finance_service.entity.Movimiento;
import com.idat.pe.finance_service.entity.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {

    // HU-07: Listar todos los movimientos de un usuario ordenados por fecha desc
    List<Movimiento> findByUsuarioIdOrderByFechaDesc(Integer usuarioId);

    // HU-07: Historial filtrado por rango de fechas
    List<Movimiento> findByUsuarioIdAndFechaBetweenOrderByFechaDesc(
            Integer usuarioId, LocalDate startDate, LocalDate endDate);

    // HU-07: Historial filtrado por tipo (Ingreso o Gasto)
    List<Movimiento> findByUsuarioIdAndTipoOrderByFechaDesc(
            Integer usuarioId, TipoMovimiento tipo);

    // HU-07: Sumar totales de Ingresos o Gastos en un rango de fechas (Para el Balance)
    @Query("SELECT COALESCE(SUM(m.monto), 0) FROM Movimiento m " +
           "WHERE m.usuarioId = :usuarioId " +
           "AND m.tipo = :tipo " +
           "AND m.fecha BETWEEN :startDate AND :endDate")
    BigDecimal sumMontoByUsuarioAndTipoAndFechas(
            @Param("usuarioId") Integer usuarioId,
            @Param("tipo") TipoMovimiento tipo,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
            
    // HU-07: Sumar totales de Ingresos o Gastos generales (Sin filtro de fecha)
    @Query("SELECT COALESCE(SUM(m.monto), 0) FROM Movimiento m " +
           "WHERE m.usuarioId = :usuarioId " +
           "AND m.tipo = :tipo")
    BigDecimal sumMontoByUsuarioAndTipo(
            @Param("usuarioId") Integer usuarioId,
            @Param("tipo") TipoMovimiento tipo);
}
