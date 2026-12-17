package com.banco.service;

import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.dto.MovimientoUpdateRequest;

import java.util.List;

/**
 * Casos de uso de movimientos (F1, F2 y F3).
 */
public interface MovimientoService {

    /**
     * Aplica un movimiento y actualiza el saldo de la cuenta.
     *
     * @throws com.banco.exception.SaldoNoDisponibleException si el saldo quedaria negativo
     */
    MovimientoResponse registrar(MovimientoRequest request);

    /** @param numeroCuenta filtro opcional */
    List<MovimientoResponse> listar(String numeroCuenta);

    MovimientoResponse obtener(Long id);

    /**
     * Corrige el valor del ultimo movimiento de la cuenta.
     * Solo se permite sobre el ultimo, porque cada movimiento guarda el saldo resultante
     * y cambiar uno intermedio dejaria inconsistentes los siguientes.
     */
    MovimientoResponse actualizar(Long id, MovimientoUpdateRequest request);

    /** Reversa el ultimo movimiento de la cuenta y devuelve su efecto sobre el saldo. */
    void eliminar(Long id);
}
