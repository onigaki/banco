package com.banco.exception;

/** F3: el movimiento dejaria la cuenta con saldo negativo. */
public class SaldoNoDisponibleException extends BusinessException {

    public static final String MENSAJE = "Saldo no disponible";

    public SaldoNoDisponibleException() {
        super(MENSAJE);
    }
}
