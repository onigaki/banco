package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;
import jakarta.validation.constraints.NotNull;

/**
 * Reemplazo de los datos editables de una cuenta (PUT /cuentas/{numeroCuenta}).
 * El numero, el saldo y el cliente no se editan: el saldo solo cambia mediante movimientos.
 */
public record CuentaUpdateRequest(
        @NotNull TipoCuenta tipoCuenta,
        @NotNull Boolean estado) {
}
