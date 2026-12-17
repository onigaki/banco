package com.banco.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** Actualizacion parcial (PATCH /clientes/{clienteId}): solo se aplican los campos no nulos. */
public record ClientePatchRequest(
        @Size(max = 100) String nombre,
        @Size(max = 20) String genero,
        @Min(0) @Max(150) Integer edad,
        @Size(max = 200) String direccion,
        @Size(max = 20) String telefono,
        @Size(min = 4, max = 60) String contrasena,
        Boolean estado) {
}
