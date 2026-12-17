package com.banco.mapper;

import com.banco.domain.entity.Cliente;
import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;

/**
 * Conversion entre {@link com.banco.domain.entity.Cliente} y sus DTO.
 * <p>
 * Mapeo manual en lugar de MapStruct: son pocos campos y asi se evita otro procesador de anotaciones.
 */
public final class ClienteMapper {

    private ClienteMapper() {
    }

    /** La contrasena se asigna en el servicio, ya cifrada. */
    public static Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setClienteId(request.clienteId().trim());
        cliente.setNombre(request.nombre());
        cliente.setGenero(request.genero());
        cliente.setEdad(request.edad());
        cliente.setIdentificacion(request.identificacion());
        cliente.setDireccion(request.direccion());
        cliente.setTelefono(request.telefono());
        cliente.setEstado(request.estado() == null || request.estado());
        return cliente;
    }

    public static ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getClienteId(),
                cliente.getNombre(),
                cliente.getGenero(),
                cliente.getEdad(),
                cliente.getIdentificacion(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.getEstado());
    }
}
