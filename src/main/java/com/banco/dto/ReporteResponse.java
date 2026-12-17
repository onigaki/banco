package com.banco.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * F4: Estado de cuenta de un cliente en un rango de fechas.
 * - cuentas: cuentas asociadas con sus saldos.
 * - movimientos: detalle de movimientos en el formato del ejemplo del enunciado.
 */
public record ReporteResponse(
        String clienteId,
        String cliente,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<ReporteCuenta> cuentas,
        List<ReporteMovimiento> movimientos) {
}
