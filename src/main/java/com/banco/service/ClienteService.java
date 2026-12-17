package com.banco.service;

import com.banco.dto.ClientePatchRequest;
import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;
import com.banco.dto.ClienteUpdateRequest;

import java.util.List;

/**
 * Casos de uso de clientes (F1).
 */
public interface ClienteService {

    ClienteResponse crear(ClienteRequest request);

    List<ClienteResponse> listar();

    ClienteResponse obtener(String clienteId);

    /** Reemplaza los datos del cliente; la contrasena solo cambia si se envia. */
    ClienteResponse actualizar(String clienteId, ClienteUpdateRequest request);

    ClienteResponse actualizarParcial(String clienteId, ClientePatchRequest request);

    /**
     * Elimina el cliente junto con sus cuentas y movimientos.
     * Para conservar el historial, la alternativa es desactivarlo con {@link #actualizarParcial}.
     */
    void eliminar(String clienteId);
}
