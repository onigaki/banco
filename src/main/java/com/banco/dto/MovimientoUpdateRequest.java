package com.banco.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Correccion del ultimo movimiento de una cuenta (PUT /movimientos/{id}). */
public record MovimientoUpdateRequest(
        @NotNull @Digits(integer = 13, fraction = 2) BigDecimal valor,
        LocalDateTime fecha) {
}
