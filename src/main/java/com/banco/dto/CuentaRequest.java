package com.banco.dto;

import com.banco.domain.enums.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/** Datos para crear una cuenta (POST /cuentas). */
public record CuentaRequest(
        @NotBlank @Pattern(regexp = "\\d{4,20}", message = "debe contener solo digitos (4 a 20)") String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal saldoInicial,
        Boolean estado,
        @NotBlank String clienteId) {
}
