package com.banco.domain;

import com.banco.domain.entity.Cuenta;
import com.banco.domain.entity.Movimiento;
import com.banco.domain.enums.TipoCuenta;
import com.banco.domain.enums.TipoMovimiento;
import com.banco.exception.BusinessException;
import com.banco.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Reglas F2 y F3 sobre la entidad Cuenta. */
class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta.setSaldoInicial(new BigDecimal("2000"));
        cuenta.setSaldoDisponible(new BigDecimal("2000"));
    }

    @Test
    void retiroActualizaSaldoYRegistraMovimiento() {
        Movimiento movimiento = cuenta.registrarMovimiento(new BigDecimal("-575"), null);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1425");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.RETIRO);
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("1425");
        assertThat(movimiento.getFecha()).isNotNull();
        assertThat(cuenta.getMovimientos()).containsExactly(movimiento);
    }

    @Test
    void depositoActualizaSaldo() {
        Movimiento movimiento = cuenta.registrarMovimiento(new BigDecimal("600"), null);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2600");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo(TipoMovimiento.DEPOSITO);
    }

    @Test
    void retiroSinSaldoLanzaSaldoNoDisponible() {
        assertThatThrownBy(() -> cuenta.registrarMovimiento(new BigDecimal("-2000.01"), null))
                .isInstanceOf(SaldoNoDisponibleException.class)
                .hasMessage("Saldo no disponible");
        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("2000");
        assertThat(cuenta.getMovimientos()).isEmpty();
    }

    @Test
    void cuentaInactivaNoAceptaMovimientos() {
        cuenta.setEstado(false);

        assertThatThrownBy(() -> cuenta.registrarMovimiento(BigDecimal.TEN, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactiva");
    }

    @Test
    void corregirMovimientoRecalculaSaldo() {
        Movimiento movimiento = cuenta.registrarMovimiento(new BigDecimal("-500"), null);

        cuenta.corregirMovimiento(movimiento, new BigDecimal("-300"), null);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1700");
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("1700");
    }
}
