package com.banco.service;

import com.banco.dto.ReporteResponse;

import java.time.LocalDate;

/**
 * Generacion del estado de cuenta (F4).
 */
public interface ReporteService {

    /**
     * @param clienteId   clave de negocio del cliente
     * @param fechaInicio primer dia del periodo (inclusive)
     * @param fechaFin    ultimo dia del periodo (inclusive)
     */
    ReporteResponse estadoDeCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
