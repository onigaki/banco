package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;

/** Actualizacion parcial (PATCH /cuentas/{numeroCuenta}): solo se aplican los campos no nulos. */
public record CuentaPatchRequest(
        TipoCuenta tipoCuenta,
        Boolean estado) {
}
