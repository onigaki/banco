package com.banco.exception;

/** Violacion de una regla de negocio (HTTP 400). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
