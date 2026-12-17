package com.banco.service;

import com.banco.domain.entity.Cliente;
import com.banco.domain.entity.Cuenta;
import com.banco.domain.entity.Movimiento;
import com.banco.domain.enums.TipoCuenta;
import com.banco.dto.MovimientoRequest;
import com.banco.dto.MovimientoResponse;
import com.banco.exception.ResourceNotFoundException;
import com.banco.exception.SaldoNoDisponibleException;
import com.banco.repository.CuentaRepository;
import com.banco.repository.MovimientoRepository;
import com.banco.service.impl.MovimientoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del servicio de movimientos con repositorios simulados.
 */
@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        Cliente cliente = new Cliente();
        cliente.setClienteId("josorio");
        cliente.setNombre("Juan Osorio");

        cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta("495878");
        cuenta.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta.setSaldoInicial(BigDecimal.ZERO);
        cuenta.setSaldoDisponible(BigDecimal.ZERO);
        cuenta.setCliente(cliente);
    }

    @Test
    void registrarDepositoGuardaMovimientoYActualizaSaldo() {
        when(cuentaRepository.findByNumeroCuentaForUpdate("495878")).thenReturn(Optional.of(cuenta));

        MovimientoResponse response = movimientoService.registrar(
                new MovimientoRequest("495878", new BigDecimal("150"), null));

        assertThat(response.saldo()).isEqualByComparingTo("150");
        assertThat(response.descripcion()).isEqualTo("Deposito de 150");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("150");
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void registrarRetiroSinSaldoNoGuardaNada() {
        when(cuentaRepository.findByNumeroCuentaForUpdate("495878")).thenReturn(Optional.of(cuenta));

        assertThatThrownBy(() -> movimientoService.registrar(
                new MovimientoRequest("495878", new BigDecimal("-10"), null)))
                .isInstanceOf(SaldoNoDisponibleException.class);
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void registrarEnCuentaInexistenteLanza404() {
        when(cuentaRepository.findByNumeroCuentaForUpdate("000000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movimientoService.registrar(
                new MovimientoRequest("000000", BigDecimal.TEN, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
