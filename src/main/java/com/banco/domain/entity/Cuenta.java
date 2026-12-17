package com.banco.domain.entity;

import com.banco.domain.enums.TipoCuenta;
import com.banco.domain.enums.TipoMovimiento;
import com.banco.exception.BusinessException;
import com.banco.exception.SaldoNoDisponibleException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuenta bancaria de un cliente.
 * <p>
 * Concentra las reglas de saldo (F2/F3) para que ningun servicio pueda modificar el saldo
 * sin validarlas. {@code saldoInicial} no cambia y {@code saldoDisponible} refleja los movimientos,
 * porque el estado de cuenta necesita ambos valores.
 */
@Entity
@Table(name = "cuenta")
@Getter
@Setter
@NoArgsConstructor
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_cuenta", nullable = false, unique = true, length = 20)
    private String numeroCuenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cuenta", nullable = false, length = 20)
    private TipoCuenta tipoCuenta;

    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "saldo_disponible", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoDisponible;

    @Column(nullable = false)
    private Boolean estado = Boolean.TRUE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "cuenta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Movimiento> movimientos = new ArrayList<>();

    public boolean estaActiva() {
        return Boolean.TRUE.equals(estado);
    }

    /**
     * Regla de negocio F2/F3: aplica un movimiento (positivo = deposito, negativo = retiro),
     * actualiza el saldo disponible y devuelve el movimiento registrado.
     */
    public Movimiento registrarMovimiento(BigDecimal valor, LocalDateTime fecha) {
        if (!estaActiva()) {
            throw new BusinessException("La cuenta " + numeroCuenta + " esta inactiva");
        }
        if (valor == null || valor.signum() == 0) {
            throw new BusinessException("El valor del movimiento debe ser distinto de cero");
        }
        BigDecimal nuevoSaldo = saldoDisponible.add(valor);
        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        this.saldoDisponible = nuevoSaldo;

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(fecha != null ? fecha : LocalDateTime.now());
        movimiento.setTipoMovimiento(TipoMovimiento.desdeValor(valor));
        movimiento.setValor(valor);
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(this);
        movimientos.add(movimiento);
        return movimiento;
    }

    /**
     * Corrige el valor (y opcionalmente la fecha) de un movimiento ya aplicado,
     * recalculando el saldo. Solo debe usarse con el ultimo movimiento de la cuenta.
     */
    public void corregirMovimiento(Movimiento movimiento, BigDecimal nuevoValor, LocalDateTime nuevaFecha) {
        if (nuevoValor == null || nuevoValor.signum() == 0) {
            throw new BusinessException("El valor del movimiento debe ser distinto de cero");
        }
        BigDecimal saldoBase = saldoDisponible.subtract(movimiento.getValor());
        BigDecimal nuevoSaldo = saldoBase.add(nuevoValor);
        if (nuevoSaldo.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        this.saldoDisponible = nuevoSaldo;
        movimiento.setValor(nuevoValor);
        movimiento.setTipoMovimiento(TipoMovimiento.desdeValor(nuevoValor));
        movimiento.setSaldo(nuevoSaldo);
        if (nuevaFecha != null) {
            movimiento.setFecha(nuevaFecha);
        }
    }

    /** Revierte el efecto de un movimiento sobre el saldo disponible. */
    public void revertirMovimiento(Movimiento movimiento) {
        BigDecimal saldoRevertido = saldoDisponible.subtract(movimiento.getValor());
        if (saldoRevertido.signum() < 0) {
            throw new SaldoNoDisponibleException();
        }
        this.saldoDisponible = saldoRevertido;
    }
}
