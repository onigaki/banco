package com.banco.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Reemplazo completo de un cliente (PUT /clientes/{clienteId}). La contrasena es opcional. */
public record ClienteUpdateRequest(
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 20) String genero,
        @Min(0) @Max(150) Integer edad,
        @NotBlank @Size(max = 20) String identificacion,
        @Size(max = 200) String direccion,
        @Size(max = 20) String telefono,
        @Size(min = 4, max = 60) String contrasena,
        @NotNull Boolean estado) {
}
