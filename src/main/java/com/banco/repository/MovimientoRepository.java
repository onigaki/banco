package com.banco.repository;

import com.banco.domain.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de movimientos, incluida la consulta del estado de cuenta.
 */
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaNumeroCuentaOrderByFechaDescIdDesc(String numeroCuenta);

    /** Ultimo movimiento registrado, por orden de insercion: la fecha puede venir en el request y no sirve para ordenar. */
    Optional<Movimiento> findFirstByCuentaIdOrderByIdDesc(Long cuentaId);

    /** Movimientos de un cliente en el intervalo [desde, hasta), con la cuenta y el cliente ya cargados. */
    @Query("""
            select m from Movimiento m
            join fetch m.cuenta c
            join fetch c.cliente cl
            where cl.clienteId = :clienteId
              and m.fecha >= :desde and m.fecha < :hasta
            order by m.fecha asc, m.id asc
            """)
    List<Movimiento> findReporte(@Param("clienteId") String clienteId,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("hasta") LocalDateTime hasta);
}
