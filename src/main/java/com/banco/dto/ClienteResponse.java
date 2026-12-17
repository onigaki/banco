package com.banco.dto;

/** La contrasena nunca se expone en las respuestas. */
public record ClienteResponse(
        Long id,
        String clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado) {
}
