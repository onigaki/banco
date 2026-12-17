package com.banco.mapper;

import com.banco.domain.entity.Movimiento;
import com.banco.domain.enums.TipoMovimiento;
import com.banco.dto.MovimientoResponse;

/**
 * Conversion de {@link com.banco.domain.entity.Movimiento} a su DTO de respuesta.
 */
public final class MovimientoMapper {

    private MovimientoMapper() {
    }

    public static MovimientoResponse toResponse(Movimiento movimiento) {
        String accion = movimiento.getTipoMovimiento() == TipoMovimiento.DEPOSITO ? "Deposito" : "Retiro";
        String descripcion = accion + " de " + movimiento.getValor().abs().stripTrailingZeros().toPlainString();
        return new MovimientoResponse(
                movimiento.getId(),
                movimiento.getFecha(),
                movimiento.getCuenta().getNumeroCuenta(),
                movimiento.getTipoMovimiento(),
                descripcion,
                movimiento.getValor(),
                movimiento.getSaldo());
    }
}
