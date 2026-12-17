package com.banco.service.impl;

import com.banco.domain.entity.Cliente;
import com.banco.domain.entity.Cuenta;
import com.banco.domain.entity.Movimiento;
import com.banco.dto.ReporteCuenta;
import com.banco.dto.ReporteMovimiento;
import com.banco.dto.ReporteResponse;
import com.banco.exception.BusinessException;
import com.banco.exception.ResourceNotFoundException;
import com.banco.repository.ClienteRepository;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import com.banco.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementacion de {@link ReporteService}.
 * <p>
 * Los movimientos se cargan con una sola consulta ({@code join fetch}) para evitar N+1,
 * y el rango es cerrado por dia: incluye todo el dia final.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final ClienteRepository clienteRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    @Override
    public ReporteResponse estadoDeCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio.isAfter(fechaFin)) {
            throw new BusinessException("La fecha inicial no puede ser posterior a la fecha final");
        }
        Cliente cliente = clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", clienteId));

        List<Movimiento> movimientos = movimientoRepository.findReporte(
                clienteId, fechaInicio.atStartOfDay(), fechaFin.plusDays(1).atStartOfDay());
        Map<String, List<Movimiento>> porCuenta = movimientos.stream()
                .collect(Collectors.groupingBy(m -> m.getCuenta().getNumeroCuenta()));

        List<ReporteCuenta> cuentas = cuentaRepository.findByClienteClienteId(clienteId).stream()
                .map(cuenta -> toReporteCuenta(cuenta, porCuenta.getOrDefault(cuenta.getNumeroCuenta(), List.of())))
                .toList();

        List<ReporteMovimiento> detalle = movimientos.stream()
                .map(m -> new ReporteMovimiento(
                        m.getFecha().toLocalDate(),
                        cliente.getNombre(),
                        m.getCuenta().getNumeroCuenta(),
                        m.getCuenta().getTipoCuenta(),
                        m.getCuenta().getSaldoInicial(),
                        m.getCuenta().getEstado(),
                        m.getValor(),
                        m.getSaldo()))
                .toList();

        return new ReporteResponse(cliente.getClienteId(), cliente.getNombre(), fechaInicio, fechaFin, cuentas, detalle);
    }

    private ReporteCuenta toReporteCuenta(Cuenta cuenta, List<Movimiento> movimientos) {
        BigDecimal creditos = movimientos.stream().map(Movimiento::getValor)
                .filter(v -> v.signum() > 0).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal debitos = movimientos.stream().map(Movimiento::getValor)
                .filter(v -> v.signum() < 0).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ReporteCuenta(cuenta.getNumeroCuenta(), cuenta.getTipoCuenta(), cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(), cuenta.getEstado(), creditos, debitos);
    }
}
