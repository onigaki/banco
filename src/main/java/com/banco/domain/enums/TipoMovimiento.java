package com.banco.domain.enums;

import java.math.BigDecimal;

/**
 * Tipo de movimiento.
 * <p>
 * Se deriva del signo del valor y no lo envia el cliente, asi el tipo y el valor nunca se contradicen.
 */
public enum TipoMovimiento {
    DEPOSITO,
    RETIRO;

    /** Valores positivos son depositos y negativos son retiros. */
    public static TipoMovimiento desdeValor(BigDecimal valor) {
        return valor.signum() >= 0 ? DEPOSITO : RETIRO;
    }
}
