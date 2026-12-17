package com.banco.mapper;

import com.banco.domain.entity.Cuenta;
import com.banco.dto.CuentaResponse;

/**
 * Conversion de {@link com.banco.domain.entity.Cuenta} a su DTO de respuesta.
 */
public final class CuentaMapper {

    private CuentaMapper() {
    }

    public static CuentaResponse toResponse(Cuenta cuenta) {
        return new CuentaResponse(
                cuenta.getId(),
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(),
                cuenta.getEstado(),
                cuenta.getCliente().getClienteId(),
                cuenta.getCliente().getNombre());
    }
}
