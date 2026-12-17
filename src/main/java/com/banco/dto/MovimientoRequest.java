package com.banco.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Registro de un movimiento (POST /movimientos).
 * valor positivo = deposito, valor negativo = retiro. La fecha es opcional (por defecto, ahora).
 */
public record MovimientoRequest(
        @NotBlank String numeroCuenta,
        @NotNull @Digits(integer = 13, fraction = 2) BigDecimal valor,
        LocalDateTime fecha) {
}
