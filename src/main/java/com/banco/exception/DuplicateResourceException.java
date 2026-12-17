package com.banco.exception;

/** Se intenta crear un recurso con una clave unica ya registrada (HTTP 409). */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
