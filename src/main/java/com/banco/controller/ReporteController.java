package com.banco.controller;

import com.banco.dto.ReporteResponse;
import com.banco.exception.BusinessException;
import com.banco.service.ReporteService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Endpoint del estado de cuenta (F4).
 * <p>
 * El enunciado pide {@code /reportes?fecha=rango fechas}; el rango llega en un solo parametro
 * con el formato {@code yyyy-MM-dd,yyyy-MM-dd}, y una sola fecha equivale a un rango de un dia.
 */
@Tag(name = "Reportes")
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    /**
     * F4: Estado de cuenta. Ejemplo: GET /api/reportes?clienteId=jlema&amp;fecha=2022-02-01,2022-02-28
     */
    @GetMapping
    public ReporteResponse estadoDeCuenta(
            @Parameter(description = "clienteId del cliente", example = "mmontalvo")
            @RequestParam String clienteId,
            @Parameter(description = "Rango 'yyyy-MM-dd,yyyy-MM-dd' (o una sola fecha)", example = "2022-02-01,2022-02-28")
            @RequestParam String fecha) {
        String[] partes = fecha.split(",");
        if (partes.length > 2) {
            throw new BusinessException("El parametro fecha debe tener el formato yyyy-MM-dd,yyyy-MM-dd");
        }
        LocalDate inicio = parsear(partes[0]);
        LocalDate fin = partes.length == 2 ? parsear(partes[1]) : inicio;
        return reporteService.estadoDeCuenta(clienteId, inicio, fin);
    }

    private LocalDate parsear(String valor) {
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessException("Fecha no valida: '" + valor.trim() + "'. Formato esperado yyyy-MM-dd");
        }
    }
}
