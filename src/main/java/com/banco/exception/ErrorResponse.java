package com.banco.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato unico de error que devuelve la API. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        List<String> detalles) {

    public static ErrorResponse of(int status, String error, String mensaje, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, mensaje, path, null);
    }

    public static ErrorResponse of(int status, String error, String mensaje, String path, List<String> detalles) {
        return new ErrorResponse(LocalDateTime.now(), status, error, mensaje, path, detalles);
    }
}
