package com.banco.dto;

import com.banco.domain.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Representacion publica de un movimiento; {@code descripcion} sigue el formato del enunciado ("Retiro de 575").
 */
public record MovimientoResponse(
        Long id,
        LocalDateTime fecha,
        String numeroCuenta,
        TipoMovimiento tipoMovimiento,
        String descripcion,
        BigDecimal valor,
        BigDecimal saldo) {
}
