package com.banco.exception;

/** El recurso solicitado no existe (HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String recurso, Object identificador) {
        super(recurso + " no encontrado: " + identificador);
    }
}
