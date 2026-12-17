package com.banco.service;

import com.banco.dto.CuentaPatchRequest;
import com.banco.dto.CuentaRequest;
import com.banco.dto.CuentaResponse;
import com.banco.dto.CuentaUpdateRequest;

import java.util.List;

/**
 * Casos de uso de cuentas (F1).
 */
public interface CuentaService {

    CuentaResponse crear(CuentaRequest request);

    /** @param clienteId filtro opcional */
    List<CuentaResponse> listar(String clienteId);

    CuentaResponse obtener(String numeroCuenta);

    CuentaResponse actualizar(String numeroCuenta, CuentaUpdateRequest request);

    CuentaResponse actualizarParcial(String numeroCuenta, CuentaPatchRequest request);

    void eliminar(String numeroCuenta);
}
