package com.banco.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.banco.exception.BusinessException;

import java.text.Normalizer;

/**
 * Tipos de cuenta admitidos.
 */
public enum TipoCuenta {
    AHORROS,
    CORRIENTE;

    /**
     * Acepta variantes como "Ahorro", "ahorros" o "Corriente" (como aparecen en los casos de uso).
     */
    @JsonCreator
    public static TipoCuenta from(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();
        if (normalizado.startsWith("AHORRO")) {
            return AHORROS;
        }
        if (normalizado.equals("CORRIENTE")) {
            return CORRIENTE;
        }
        throw new BusinessException("Tipo de cuenta no valido: " + valor + ". Valores permitidos: AHORROS, CORRIENTE");
    }
}
